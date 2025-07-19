package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.clients.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/service-providers")
@RequiredArgsConstructor
public class IntegrationDetailsRestController {

    private final IntegrationDetailsService integrationDetailsService;

    @PostMapping("/integration-details")
    @PreAuthorize("hasAnyAuthority('UPDATE_PAYMENTS', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Payments", action = "Upsert Integration Credentials", actionType = ActionType.UPDATE)
    public IntegrationDetails upsertIntegrationDetails(@RequestBody CreateIntegrationDetailsRequest request) {
        return integrationDetailsService.upsertIntegrationDetails(request);
    }

    @PreAuthorize("hasAnyAuthority('READ_PAYMENTS', 'SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/{serviceProviderId}/integration-details")
    public IntegrationDetails getIntegrationDetails(@PathVariable Long serviceProviderId) {
        return integrationDetailsService.getIntegrationDetails(serviceProviderId);
    }

}
