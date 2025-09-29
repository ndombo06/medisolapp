package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.dto.request.CreateCouncilIntegrationDetailsRequest;
import com.invenico.maas.billing.dto.request.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import com.invenico.maas.usermanager.permissions.CanReadPayments;
import com.invenico.maas.usermanager.permissions.CanUpdatePayments;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/")
@RequiredArgsConstructor
public class IntegrationDetailsRestController {

    private final IntegrationDetailsService integrationDetailsService;

    @PostMapping("/service-providers/integration-details")
    @CanUpdatePayments
    @Audit(resource = "Payments", action = "Upsert Integration Credentials", actionType = ActionType.UPDATE)
    public IntegrationDetails upsertIntegrationDetails(@RequestBody CreateIntegrationDetailsRequest request) {
        return integrationDetailsService.upsertIntegrationDetails(request);
    }

    @GetMapping("/service-providers/{serviceProviderId}/integration-details")
    @CanReadPayments
    public IntegrationDetails getIntegrationDetails(@PathVariable Long serviceProviderId) {
        return integrationDetailsService.getIntegrationDetails(serviceProviderId);
    }

    @PostMapping("/city-council/integration-details")
    @CanUpdatePayments
    @Audit(resource = "Payments", action = "Upsert Integration Credentials", actionType = ActionType.UPDATE)
    public CouncilIntegrationDetails upsertCityCouncilIntegrationDetails(
            @RequestBody CreateCouncilIntegrationDetailsRequest request) {
        return integrationDetailsService.upsertCityCouncilIntegrationDetails(request);
    }

    @GetMapping("/city-council/integration-details")
    @CanReadPayments
    public List<CouncilIntegrationDetails> getAllIntegrationDetails() {
        return integrationDetailsService.findAllIntegrationDetails();
    }

}
