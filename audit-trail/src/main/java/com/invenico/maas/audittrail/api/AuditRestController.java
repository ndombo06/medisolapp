package com.invenico.maas.audittrail.api;

import com.invenico.maas.audittrail.context.Audit;
import com.invenico.maas.audittrail.context.AuditService;
import java.time.LocalDate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/audits")
public class AuditRestController {

    public final AuditService auditService;

    public AuditRestController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Audit> getById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(auditService.findById(id));
    }

    @GetMapping("/all/{page}/{size}")
    public ResponseEntity<Page<Audit>> getAll(@PathVariable int page, @PathVariable int size,
                                              @RequestParam(required = false) String search) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(auditService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreated")), search));
    }

    @GetMapping("/date-range/{page}/{size}")
    public ResponseEntity<Page<Audit>> getAll(@PathVariable Integer page,
                                              @PathVariable Integer size,
                                              @RequestParam(required = false) String search,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(auditService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreated")), search, startDate, endDate));

    }


}
