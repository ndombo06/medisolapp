package com.invenico.maas.members.utils;

import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import com.invenico.maas.members.model.Feedback;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class FeedbackSpecifications {

    public static Specification<Feedback> withFilters(Long providerId, FeedbackStatus status, FeedbackType type) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (providerId != null) {
                predicates.add(cb.equal(root.get("serviceProviderId"), providerId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
