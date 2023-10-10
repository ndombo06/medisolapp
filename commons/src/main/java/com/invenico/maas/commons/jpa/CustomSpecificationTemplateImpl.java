package com.invenico.maas.commons.jpa;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.commons.model.BaseEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Arrays;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.jpa.domain.Specification;

@Slf4j
public class CustomSpecificationTemplateImpl<T> implements Specification<T> {

    private final SearchCriteria searchCriteria;

    CustomSpecificationTemplateImpl(SearchCriteria searchCriteria) {
        this.searchCriteria = searchCriteria;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        val keys = searchCriteria.getKey().split(Pattern.quote("."));


        if (searchCriteria.getOperation().equalsIgnoreCase(Operations.GREATER_THAN.sign)) {

            return builder.greaterThanOrEqualTo(getRoot(searchCriteria.getKey(), root, builder, keys),
                    searchCriteria.getValue().toString());

        } else if (searchCriteria.getOperation().equalsIgnoreCase(Operations.LESS_THAN.sign)) {

            return builder.lessThanOrEqualTo(getRoot(searchCriteria.getKey(), root, builder, keys), searchCriteria.getValue().toString());

        } else if (searchCriteria.getOperation().equalsIgnoreCase(Operations.EQUALS.sign)) {

            val type = getRoot(searchCriteria.getKey(), root, builder, keys).getJavaType();

            if (type.equals(String.class)) {
                log.debug("### Specification binding parameter type is String");
                return builder.like(getRoot(searchCriteria.getKey(), root, builder, keys), "%" + searchCriteria.getValue() + "%");
            } else if (type.equals(Boolean.class) || type.isAssignableFrom(Boolean.class) || type.getName().equalsIgnoreCase("boolean")) {
                log.debug("### Specification binding parameter type is boolean");
                return builder.equal(getRoot(searchCriteria.getKey(), root, builder, keys), Boolean.parseBoolean(String.valueOf(searchCriteria.getValue())));
            } else if (type.getSuperclass().equals(BaseEntity.class)) {
                return builder.equal(root.get(searchCriteria.getKey()).get("id"), searchCriteria.getValue());
            } else if (type.getSuperclass().equals(AbstractAuditingEntity.class)) {
                return builder.equal(root.get(searchCriteria.getKey()).get("id"), searchCriteria.getValue());
            } else if (type.getSuperclass().equals(Enum.class)) {
                return builder.like(getRoot(searchCriteria.getKey(), root, builder, keys).as(String.class), "%" + searchCriteria.getValue() + "%");
            } else
                log.debug("### Specification binding parameter type is {}", type.getName());
            return builder.equal(getRoot(searchCriteria.getKey(), root, builder, keys), searchCriteria.getValue());
        }

        return null;
    }

    private Expression getRoot(String key, Root<T> root, CriteriaBuilder builder, String... keys) {

        Arrays.asList(keys).forEach(key1 -> log.trace("### {}", key1));

        if (keys.length > 1) {

            var newRoot = root.get(keys[0]);

            for (int i = 1; i < (keys.length - 1); i++) {
                newRoot = newRoot.get(keys[i]);
            }

            return newRoot.get(keys[keys.length - 1]);
        }

        return root.get(key);
    }

}
