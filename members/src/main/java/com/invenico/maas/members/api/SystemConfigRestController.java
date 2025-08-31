package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.model.SystemConfigs;
import com.invenico.maas.members.dto.request.SystemConfigsRequest;
import com.invenico.maas.members.service.SystemConfigsService;
import com.invenico.maas.usermanager.permissions.CanChangeConfigs;
import com.invenico.maas.usermanager.permissions.CanReadConfigs;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/system-configs")
public class SystemConfigRestController {

    private final SystemConfigsService systemConfigsService;

    public SystemConfigRestController(SystemConfigsService systemConfigsService) {
        this.systemConfigsService = systemConfigsService;
    }

    @PostMapping
    @CanChangeConfigs
    @Audit(resource = "Configs", action = "Update Configs", actionType = ActionType.UPDATE)
    public SystemConfigs createOrUpdate(SystemConfigsRequest request) {
        return systemConfigsService.create(request);
    }

    @GetMapping("/{configId}")
    @CanReadConfigs
    public SystemConfigs getConfigById(@PathVariable Long configId) {
        return systemConfigsService.findConfigById(configId);
    }

    @GetMapping("/all")
    @CanReadConfigs
    public List<SystemConfigs> getAllParameters() {
        return systemConfigsService.findAll();
    }
}