package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.clients.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import com.invenico.maas.usermanager.permissions.CanReadPayments;
import com.invenico.maas.usermanager.permissions.CanUpdatePayments;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/service-providers")
@RequiredArgsConstructor
public class IntegrationDetailsRestController {

    private final IntegrationDetailsService integrationDetailsService;

    @PostMapping("/integration-details")
    @CanUpdatePayments
    @Audit(resource = "Payments", action = "Upsert Integration Credentials", actionType = ActionType.UPDATE)
    public IntegrationDetails upsertIntegrationDetails(@RequestBody CreateIntegrationDetailsRequest request) {
        return integrationDetailsService.upsertIntegrationDetails(request);
    }

    @GetMapping("/{serviceProviderId}/integration-details")
    @CanReadPayments
    public IntegrationDetails getIntegrationDetails(@PathVariable Long serviceProviderId) {
        return integrationDetailsService.getIntegrationDetails(serviceProviderId);
    }
}
