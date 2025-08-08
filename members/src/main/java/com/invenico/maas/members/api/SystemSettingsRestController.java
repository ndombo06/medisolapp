package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.SystemSettingsRequest;
import com.invenico.maas.members.model.SystemSettings;
import com.invenico.maas.members.service.SystemSettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/system-settings")
public class SystemSettingsRestController {

  private final SystemSettingsService systemSettingsService;

  public SystemSettingsRestController(SystemSettingsService systemSettingsService) {
    this.systemSettingsService = systemSettingsService;
  }

  @PostMapping
  @Audit(resource = "Settings", action = "Update Settings", actionType = ActionType.UPDATE)
  public SystemSettings createOrUpdate(SystemSettingsRequest request) {
    return systemSettingsService.create(request);
  }

  @GetMapping
  public SystemSettings getSettings(@RequestParam(required = false) Long id) {
    return systemSettingsService.findSettings(id);
  }

}
