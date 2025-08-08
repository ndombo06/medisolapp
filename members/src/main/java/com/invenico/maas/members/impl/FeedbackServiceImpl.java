package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.dto.request.FeedbackRequestDto;
import com.invenico.maas.members.dto.response.FeedbackResponseDto;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import com.invenico.maas.members.model.ClinicVisit;
import com.invenico.maas.members.model.Feedback;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.ClinicVisitRepository;
import com.invenico.maas.members.repository.FeedbackRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.service.FeedbackService;
import com.invenico.maas.members.utils.FeedbackSpecifications;
import com.invenico.maas.members.utils.ReferenceGenerator;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    private final ClinicVisitRepository clinicVisitRepository;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final MemberRepository memberRepository;

    @Override
    public FeedbackResponseDto submitFeedback(final FeedbackRequestDto request) {

        final ClinicVisit visit = clinicVisitRepository.findById(request.getVisitId())
                .orElseThrow(() -> new InvalidRequestException("Invalid Visit Id"));

        final Member member = memberRepository.findByMemberNumber(request.getMemberNumber())
                .orElseThrow(() -> new InvalidRequestException("Invalid Member Number"));

        final String reference = ReferenceGenerator.generate();
        final Feedback feedback = new Feedback();
        feedback.setMemberNumber(request.getMemberNumber());
        feedback.setMemberName(member.getName());
        feedback.setType(request.getType());
        feedback.setDescription(request.getDescription());
        feedback.setReference(reference);
        feedback.setVisitId(visit.getId());
        feedback.setServiceProviderId(visit.getServiceProvider().getId());
        feedback.setServiceProviderName(visit.getServiceProvider().getName());
        feedbackRepository.save(feedback);

        return new FeedbackResponseDto(reference, "Feedback submitted successfully");
    }

    @Override
    public Page<Feedback> findByProviderStatusType(final Long serviceProviderId, final FeedbackStatus status,
                                                   final FeedbackType type, final PageRequest pageRequest) {
        return feedbackRepository.findAll(FeedbackSpecifications.withFilters(serviceProviderId, status, type),
                pageRequest);
    }

    @Override
    public List<Feedback> findFeedbackByMember() {
        return feedbackRepository.findAllByMemberNumber(authenticatedUserUtil.getUsername());
    }
}
