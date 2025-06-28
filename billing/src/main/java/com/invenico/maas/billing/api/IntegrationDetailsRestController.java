package com.invenico.maas.billing.api;

import com.invenico.maas.billing.clients.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/service-providers")
@RequiredArgsConstructor
public class IntegrationDetailsRestController {

    private final IntegrationDetailsService integrationDetailsService;

    @PostMapping("/integration-details")
    public IntegrationDetails upsertIntegrationDetails(@RequestBody CreateIntegrationDetailsRequest request) {
        return integrationDetailsService.upsertIntegrationDetails(request);
    }

    @GetMapping("/{serviceProviderId}/integration-details")
    public IntegrationDetails getIntegrationDetails(@PathVariable Long serviceProviderId) {
        return integrationDetailsService.getIntegrationDetails(serviceProviderId);
    }

}
