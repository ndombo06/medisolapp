package com.invenico.maas.audittrail.context;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;

public interface AuditActionRepository extends JpaRepository<Audit, Long>, JpaSpecificationExecutor<Audit> {

    Page<Audit> findAllByDateCreatedIsBetween(Date startDate, Date endDate, Pageable pageable);

    Collection<Audit> findAllByDateCreatedIsBetweenOrderByDateCreatedDesc(LocalDateTime startDate, LocalDateTime endDate);
}
