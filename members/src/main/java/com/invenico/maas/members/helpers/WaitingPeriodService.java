package com.invenico.maas.members.helpers;
/*
import static java.util.Objects.nonNull;
import static org.apache.commons.collections.CollectionUtils.isEmpty;

import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.model.PreviousMembershipScheme;
import com.invenico.maas.members.model.WaitingPeriod;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class WaitingPeriodService {

    public static List<MemberWaitingPeriod> determineWaitingPeriodForLateRegistration(Member member,
                                                                                      List<Benefit> benefits) {

        //apply mandatory waiting period
        List<MemberWaitingPeriod> mandatoryWaitingPeriods = applyMandatoryPeriod(benefits, member);

        Set<PreviousMembershipScheme> schemes = getPreviousSchemes(member);

        List<MemberWaitingPeriod> memberWaitingPeriods = new ArrayList<>(mandatoryWaitingPeriods);

        if (member.isWaitingPeriodEnabled()) {
            boolean memberHasMoreThan90DaysAfterPreviousScheme =
                    checkIfMemberHasMoreThan90DaysAfterPreviousScheme(schemes);

            if (memberHasMoreThan90DaysAfterPreviousScheme) { //More than 90 days or has no previous medical aid

                List<MemberWaitingPeriod> generalWaitingPeriods = applyGeneralPeriod(benefits, member); // 3 months GWP apply
                memberWaitingPeriods.addAll(generalWaitingPeriods);
                List<MemberWaitingPeriod> conditionWaitingPeriods = applyConditionWaitingPeriod(benefits,
                        member); // CSWP apply
                memberWaitingPeriods.addAll(conditionWaitingPeriods);

            } else { // Less than 90 days

                boolean memberHasMoreThan24DaysInPreviousScheme =
                        checkIfMemberHasMoreThan24DaysInPreviousScheme(schemes);

                if (memberHasMoreThan24DaysInPreviousScheme) { // More than 24 Months
                    List<MemberWaitingPeriod> conditionWaitingPeriods = applyConditionWaitingPeriod(
                            benefits, member);
                    memberWaitingPeriods.addAll(conditionWaitingPeriods);

                } else { // Less than 24 months

                    List<MemberWaitingPeriod> remainingMonthsWaitingPeriods = applyRemainingMonths(
                            benefits, member, schemes);
                    memberWaitingPeriods.addAll(remainingMonthsWaitingPeriods);
                }
            }
        }

        applyNoWaitingPeriodForOtherBenefits(memberWaitingPeriods, benefits, member);

        return memberWaitingPeriods;

    }

    private static Set<PreviousMembershipScheme> getPreviousSchemes(Member member) {
        if (nonNull(member)) {
            return member.getPreviousMembershipSchemes();
        }

        return new HashSet<>();
    }

    public static List<MemberWaitingPeriod> determineWaitingPeriod(Member member, List<Benefit> benefits) {

        //apply mandatory waiting period
        List<MemberWaitingPeriod> mandatoryWaitingPeriods = applyMandatoryPeriod(benefits, member);

        Set<PreviousMembershipScheme> schemes = getPreviousSchemes(member);
        boolean isWaitingPeriodEnabled = determineIfWaitingPeriodIsEnabled(member);

        List<MemberWaitingPeriod> memberWaitingPeriods = new ArrayList<>(mandatoryWaitingPeriods);

        if (member.isWaitingPeriodEnabled()) { //Is waiting period enabled

            boolean memberHasMoreThan90DaysAfterPreviousScheme =
                    checkIfMemberHasMoreThan90DaysAfterPreviousScheme(
                            schemes);

            if (memberHasMoreThan90DaysAfterPreviousScheme) { //More than 90 days or has no previous medical aid

                List<MemberWaitingPeriod> generalWaitingPeriods = applyGeneralPeriod(benefits, member);
                memberWaitingPeriods.addAll(generalWaitingPeriods);
                List<MemberWaitingPeriod> conditionWaitingPeriods = applyConditionWaitingPeriod(benefits,
                        member);
                memberWaitingPeriods.addAll(conditionWaitingPeriods);
            } else { // Less than 90 days

                boolean memberHasMoreThan24DaysInPreviousScheme =
                        checkIfMemberHasMoreThan24DaysInPreviousScheme(schemes);

                if (memberHasMoreThan24DaysInPreviousScheme) { // More than 24 Months
                    List<MemberWaitingPeriod> conditionWaitingPeriods = applyConditionWaitingPeriod(
                            benefits, member);
                    memberWaitingPeriods.addAll(conditionWaitingPeriods);
                } else { // Less than 24 months

                    if (member.isPreExistingCondition()) { // Member suffer from pre-existing condition
                        List<MemberWaitingPeriod> conditionWaitingPeriods = applyConditionWaitingPeriod(
                                benefits, member);
                        memberWaitingPeriods.addAll(conditionWaitingPeriods);
                    } else { // Member does not suffer from pre-existing condition

                        List<MemberWaitingPeriod> remainingMonthsWaitingPeriods = applyRemainingMonths(
                                benefits, member, schemes);
                        memberWaitingPeriods.addAll(remainingMonthsWaitingPeriods);
                    }
                }
            }
        }

        applyNoWaitingPeriodForOtherBenefits(memberWaitingPeriods, benefits, member);

        return memberWaitingPeriods;

    }

    private static boolean determineIfWaitingPeriodIsEnabled(Member member) {
        if (nonNull(member)) {
            return member.isWaitingPeriodEnabled();
        }
        return true;
    }

    public static List<MemberWaitingPeriod> applyMandatoryPeriod(List<Benefit> benefits, Member member) {
        return benefits.stream()
                .filter(benefit -> benefit.getWaitingPeriod().isMandatoryWaitingPeriod())
                .map(benefit -> getMemberWaitingPeriod(member, benefit)).toList();
    }

    public static List<MemberWaitingPeriod> applyGeneralPeriod(List<Benefit> benefits,
                                                               Member member) {

        return benefits.stream()
                .filter(benefit -> !benefit.getWaitingPeriod().isMandatoryWaitingPeriod())
                .filter(benefit -> benefit.getWaitingPeriod().isGeneralWaitingPeriod())
                .map(benefit -> getMemberWaitingPeriod(member, benefit)).toList();
    }

    public static List<MemberWaitingPeriod> applyConditionWaitingPeriod(List<Benefit> benefits,
                                                                        Member member) {

        return benefits.stream()
                .filter(benefit -> !benefit.getWaitingPeriod().isMandatoryWaitingPeriod() &&
                        !benefit.getWaitingPeriod().isGeneralWaitingPeriod())
                .map(benefit -> getMemberWaitingPeriod(member, benefit)).toList();
    }

    private static MemberWaitingPeriod getMemberWaitingPeriod(Member member, Benefit benefit) {
        WaitingPeriod waitingPeriod = benefit.getWaitingPeriod();

        int months = waitingPeriod.getWaitingPeriodMonths();

        LocalDate expiryDate = LocalDate.now().plusMonths(months);

        MemberWaitingPeriod memberWaitingPeriod = new MemberWaitingPeriod();
        memberWaitingPeriod.setMemberId(nonNull(member) ? member.getId() : null);
        memberWaitingPeriod.setBenefit(benefit);
        memberWaitingPeriod.setStartDate(LocalDate.now());
        memberWaitingPeriod.setEndDate(expiryDate);
        return memberWaitingPeriod;
    }

    public static boolean checkIfMemberHasMoreThan90DaysAfterPreviousScheme(
            Set<PreviousMembershipScheme> schemes) {

        if (isEmpty(schemes)) {
            return true;
        }

        Optional<PreviousMembershipScheme> optionalPreviousMembershipScheme = schemes.stream()
                .max(Comparator.comparing((PreviousMembershipScheme::getEndDate)));

        if (optionalPreviousMembershipScheme.isPresent()) {
            LocalDate todayDate = LocalDate.now();
            PreviousMembershipScheme scheme = optionalPreviousMembershipScheme.get();

            long days = ChronoUnit.DAYS.between(scheme.getEndDate(), todayDate);

            return days >= 90;
        }
        return false;
    }

    public static boolean checkIfMemberHasMoreThan24DaysInPreviousScheme(
            Set<PreviousMembershipScheme> schemes) {

        if (isEmpty(schemes)) {
            return false;
        }

        return schemes.stream()
                .anyMatch(WaitingPeriodService::checkSchemeDuration);

    }

    private static boolean checkSchemeDuration(PreviousMembershipScheme scheme) {

        long days = ChronoUnit.DAYS.between(scheme.getStartDate(), scheme.getEndDate());

        return days >= 24;
    }

    private static Long getMonthsForPreviousScheme(Set<PreviousMembershipScheme> schemes) {
        Optional<PreviousMembershipScheme> optionalPreviousMembershipScheme = schemes.stream()
                .max(Comparator.comparing((PreviousMembershipScheme::getEndDate)));

        if (optionalPreviousMembershipScheme.isPresent()) {

            PreviousMembershipScheme scheme = optionalPreviousMembershipScheme.get();
            return ChronoUnit.DAYS.between(scheme.getStartDate(), scheme.getEndDate());
        }

        return 0L;
    }

    public static List<MemberWaitingPeriod> applyRemainingMonths(List<Benefit> benefits,
                                                                 Member member, Set<PreviousMembershipScheme> schemes) {

        long monthsForPreviousScheme = getMonthsForPreviousScheme(schemes);

        return benefits.stream()
                .filter(benefit -> !benefit.getWaitingPeriod().isMandatoryWaitingPeriod())
                .filter(benefit -> {
                    WaitingPeriod waitingPeriod = benefit.getWaitingPeriod();

                    int months = waitingPeriod.getWaitingPeriodMonths();

                    return monthsForPreviousScheme < months; //Waiting period saved in the previous scheme
                })
                .map(benefit -> {

                    WaitingPeriod waitingPeriod = benefit.getWaitingPeriod();

                    int months = waitingPeriod.getWaitingPeriodMonths();

                    long remainingMonths = months - monthsForPreviousScheme;

                    MemberWaitingPeriod memberWaitingPeriod = new MemberWaitingPeriod();

                    LocalDate expiryDate = LocalDate.now().plusMonths(remainingMonths);
                    memberWaitingPeriod.setMemberId(nonNull(member) ? member.getId() : null);
                    memberWaitingPeriod.setBenefit(benefit);
                    memberWaitingPeriod.setStartDate(LocalDate.now());
                    memberWaitingPeriod.setEndDate(expiryDate);
                    return memberWaitingPeriod;
                }).toList();
    }

    public static void applyNoWaitingPeriodForOtherBenefits(
            List<MemberWaitingPeriod> memberWaitingPeriods, List<Benefit> benefits, Member member) {

        List<Benefit> benefitsWithPeriodCalculated = memberWaitingPeriods.stream()
                .map(MemberWaitingPeriod::getBenefit)
                .toList();

        benefits.forEach(benefit -> {
            if (!benefitsWithPeriodCalculated.contains(benefit)) {
                MemberWaitingPeriod memberWaitingPeriod = new MemberWaitingPeriod();
                memberWaitingPeriod.setMemberId(nonNull(member) ? member.getId() : null);
                memberWaitingPeriod.setBenefit(benefit);
                memberWaitingPeriod.setStartDate(LocalDate.now());
                memberWaitingPeriod.setEndDate(LocalDate.now());

                memberWaitingPeriods.add(memberWaitingPeriod);
            }
        });

    }
}
*/