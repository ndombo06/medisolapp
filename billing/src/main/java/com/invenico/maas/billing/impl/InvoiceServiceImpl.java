package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.enums.InvoiceType;
import com.invenico.maas.billing.events.SendInvoiceEvent;
import com.invenico.maas.billing.mappers.InvoiceMapper;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.members.enums.PlanType;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.utils.BillingCycleUtil;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.invenico.maas.members.enums.Relationship.SELF;
import static java.util.Objects.nonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final InvoiceMapper invoiceMapper;

    private final SystemConfigsRepository systemConfigsRepository;

    private final MemberRepository memberRepository;

    private final BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Override
    public InvoiceResponse findInvoiceById(Long invoiceId) {

        final Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
        return invoiceMapper.map(invoice);
    }

    @Override
    public Invoice findInvoice(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
    }

    @Override
    public Page<InvoiceResponse> findAllInvoicesByMemberId(Long memberId, InvoiceStatus status,
                                                           PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByMemberIdAndStatus(memberId, status, pageRequest)
                    .map(invoiceMapper::map);
        }
        return invoiceRepository.findAllByMemberId(memberId, pageRequest)
                .map(invoiceMapper::map);
    }

    @Override
    public Page<InvoiceResponse> findAll(InvoiceStatus status, PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByStatus(status, pageRequest)
                    .map(invoiceMapper::map);
        }
        return invoiceRepository.findAll(pageRequest)
                .map(invoiceMapper::map);
    }

    @Override
    public InvoiceResponse resendInvoice(Long invoiceId, HttpServletRequest servletRequest) {
        val invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice not found"));

        applicationEventPublisher.publishEvent(new SendInvoiceEvent(this, invoice, servletRequest));

        return invoiceMapper.map(invoice);
    }

    @Override
    public Page<InvoiceResponse> findAllMemberInvoices(final PageRequest pageRequest, InvoiceStatus status) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        if (status != null) {
            return invoiceRepository.findAllByMemberMemberNumberAndStatus(memberNumber, status, pageRequest)
                    .map(invoiceMapper::map);
        }
        return invoiceRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(invoiceMapper::map);
    }

    @Override
    @Transactional
    public void processUpgradedMemberBilling(final Member primaryMember, final Member previousPrimaryMember) {
        log.info("---> Processing billing for upgraded member [{}]", primaryMember.getId());

        final LocalDate today = LocalDate.now();
        final BillingCycle cycle = primaryMember.getPlan().getBillingCycle();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

        final boolean anyPaid = invoiceRepository.existsByMemberIdAndPeriodBilledAndStatusAndInvoiceType(
                previousPrimaryMember.getId(), billingPeriodKey, InvoiceStatus.PAID, InvoiceType.MEMBER_DEPENDENT);

        if (!anyPaid) {
            createMemberInvoice(primaryMember);
        }
    }

    @Override
    public void save(final Invoice invoice) {
        invoiceRepository.save(invoice);
    }

    @Override
    public Invoice processDependentBilling(final Member dependent, final Member primaryMember) {
        log.info("---> Processing billing for new dependent [{}]", dependent.getId());

        final Plan plan = dependent.getPlan();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(plan.getBillingCycle(), LocalDate.now());

        final Invoice invoice =
                createBaseInvoice(primaryMember, plan.getName(), dependent, InvoiceType.MEMBER_DEPENDENT,
                        billingPeriodKey, plan.getCurrency(), plan.getPrice());
        final Invoice persisted = invoiceRepository.save(invoice);
        persisted.setInvoiceNumber(invoiceNumber(persisted));
        return invoiceRepository.save(persisted);
    }

    @Override
    @Transactional
    public Invoice createMemberInvoice(final Member member) {
        log.info("---> Process invoice for member id [{}]", member.getId());

        final Plan plan = member.getPlan();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(plan.getBillingCycle(), LocalDate.now());

        final Invoice invoice = createBaseInvoice(member, plan.getName(), member, InvoiceType.MEMBER_PRIMARY,
                billingPeriodKey, plan.getCurrency(), plan.getPrice());
        final Invoice persisted = invoiceRepository.save(invoice);
        persisted.setInvoiceNumber(invoiceNumber(persisted));
        return invoiceRepository.save(persisted);
    }

    @Override
    public void createSmeInvoice(final Member member, final BillingCycle billingCycle) {
        log.info("---> Process invoice for sme id [{}]", member.getId());

        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(billingCycle, LocalDate.now());

        final String smeSubscriptionFee = systemConfigsRepository.findValueByParameter(Parameters.SME_SUBSCRIPTION_FEE)
                .orElse("10");

        final String currency = systemConfigsRepository.findValueByParameter(Parameters.SME_SUBSCRIPTION_CURRENCY)
                .orElse("USD");

        final Invoice invoice = createBaseInvoice(member, null, member, InvoiceType.SME_SUBSCRIPTION,
                billingPeriodKey, Currency.valueOf(currency), BigDecimal.valueOf(Double.parseDouble(smeSubscriptionFee)));

        final Invoice persisted = invoiceRepository.save(invoice);
        persisted.setInvoiceNumber(invoiceNumber(persisted));
        invoiceRepository.save(persisted);
    }

    @Override
    public void createCashFuneralInvoice(final Member member, final BillingCycle billingCycle) {
        log.info("---> Process invoice for cash funeral id [{}]", member.getId());

        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(billingCycle, LocalDate.now());

        final String fee = systemConfigsRepository.findValueByParameter(Parameters.CASH_FUNERAL_COVER_PREMIUM)
                .orElse("0.5");

        final String currency = systemConfigsRepository.findValueByParameter(Parameters.CASH_FUNERAL_COVER_PREMIUM_CURRENCY)
                .orElse("USD");

        final Invoice invoice = createBaseInvoice(member, null, member, InvoiceType.CASH_FUNERAL_COVER,
                billingPeriodKey, Currency.valueOf(currency), BigDecimal.valueOf(Double.parseDouble(fee)));

        final Invoice persisted = invoiceRepository.save(invoice);
        persisted.setInvoiceNumber(invoiceNumber(persisted));
        invoiceRepository.save(persisted);
    }

    @Transactional
    @Override
    public void updateMemberBilling(Member member, LocalDate today) {
        final BillingCycle cycle = member.getPlan().getBillingCycle();
        final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);

        if (!today.equals(cycleStart)) {
            return;
        }

        final InvoiceType invoiceType = SELF == member.getRelationship()
                ? InvoiceType.MEMBER_PRIMARY
                : InvoiceType.MEMBER_DEPENDENT;

        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

        boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                member.getId(), billingPeriodKey, invoiceType);

        if (alreadyInvoiced) {
            log.info("Invoice already exists for member [{}] for [{}]", member.getId(), billingPeriodKey);
            return;
        }

        createMemberInvoice(member);

        member.setRemainingVisits(0);
        member.setLastResetDate(cycleStart);
        final LocalDate next = BillingCycleUtil.nextCycleStart(cycleStart, cycle);
        member.setNextBillingDate(next);
        memberRepository.save(member);

        log.info("Invoice created for member [{}] for [{}]", member.getId(), billingPeriodKey);
    }

    @Transactional
    @Override
    public void updateSmeBilling(Member member, LocalDate today) {

        final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, billingCycle);

        if (!today.equals(cycleStart)) {
            return;
        }

        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(billingCycle, today);

        boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                member.getId(), billingPeriodKey, InvoiceType.SME_SUBSCRIPTION);

        if (alreadyInvoiced) {
            log.info("Invoice already exists for SME [{}] for [{}]", member.getId(), billingPeriodKey);
            return;
        }

        this.createSmeInvoice(member, billingCycle);
        log.info("Invoice created for SME [{}] for [{}]", member.getId(), billingPeriodKey);
    }

    @Transactional
    @Override
    public void updateFuneralCoverBilling(Member member, LocalDate today) {
        final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, billingCycle);

        // Only bill if today is the start of the funeral cover billing cycle
        if (!today.equals(cycleStart)) {
            return;
        }

        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(billingCycle, today);

        boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                member.getId(), billingPeriodKey, InvoiceType.CASH_FUNERAL_COVER);

        if (alreadyInvoiced) {
            log.info("Invoice already exists for funeral cover [{}] for [{}]", member.getId(), billingPeriodKey);
            return;
        }

        this.createCashFuneralInvoice(member, billingCycle);
        log.info("Invoice created for funeral cover [{}] for [{}]", member.getId(), billingPeriodKey);
    }

    private Invoice createBaseInvoice(final Member billedMember, final PlanType planName,
                                      final Member contextMember,
                                      final InvoiceType type, final String billingPeriodKey,
                                      final Currency currency, final BigDecimal amount) {
        final Invoice invoice = new Invoice();
        invoice.setMember(billedMember);
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setEmail(billedMember.getEmail());
        invoice.setBilledTo(billedMember.getName());
        invoice.setCurrency(currency);
        invoice.setPeriodBilled(billingPeriodKey);
        invoice.setInvoicingDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusMonths(1).minusDays(5));
        invoice.setTotal(amount);
        invoice.setInvoiceType(type);
        invoice.setPlanName(planName);
        invoice.setMemberName(contextMember.getName());
        invoice.setMemberNumber(contextMember.getMemberNumber());
        return invoice;
    }

    private String invoiceNumber(final Invoice invoice) {
        LocalDate now = LocalDate.now();
        String yyMM = now.format(DateTimeFormatter.ofPattern("yyMM"));
        String idPart = String.format("%06d", invoice.getId());
        return yyMM + idPart;
    }

}
