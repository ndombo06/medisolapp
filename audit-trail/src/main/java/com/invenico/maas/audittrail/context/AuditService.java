package com.invenico.maas.audittrail.context;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

import static java.util.Objects.isNull;

@Slf4j
@Component
public class AuditService {

    public final AuditActionRepository auditActionRepository;

    public AuditService(AuditActionRepository auditActionRepository) {
        this.auditActionRepository = auditActionRepository;
    }


    public Audit findById(Long id) {
        return auditActionRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Audit not found"));
    }

    public Page<Audit> findAll(PageRequest pageRequest, String search) {
        if (isNull(search)) {
            return this.auditActionRepository.findAll(pageRequest);
        } else {
            Specification<Audit> spec = (new CustomSpecificationTemplateImplBuilder<Audit>())
                    .buildSpecification(search);
            return this.auditActionRepository.findAll(spec, pageRequest);
        }
    }


    public Page<Audit> findAll(PageRequest pageRequest, String search, LocalDate startDate, LocalDate endDate) {

        Timestamp startDateTime = Timestamp.valueOf(LocalDateTime.of(startDate, LocalTime.of(0, 0)));

        Timestamp endDateTime = Timestamp.valueOf(LocalDateTime.of(endDate, LocalTime.of(23, 59)));

        if (isNull(search)) {

            return this.auditActionRepository.findAllByDateCreatedIsBetween(startDateTime, endDateTime, pageRequest);

        } else {

            Specification<Audit> spec = (new CustomSpecificationTemplateImplBuilder<Audit>())
                    .buildSpecification(search);

            spec = spec.and(isBetween(startDateTime, endDateTime));

            return this.auditActionRepository.findAll(spec, pageRequest);
        }
    }

    public static Specification<Audit> isBetween(Date startDate,
                                                 Date endDate) {
        return (root, query, builder) -> builder.between(root.get("dateTime"),
                startDate, endDate);
    }
}
