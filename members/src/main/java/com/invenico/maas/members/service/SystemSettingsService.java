package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.SystemSettingsRequest;
import com.invenico.maas.members.model.SystemSettings;

public interface SystemSettingsService {

  SystemSettings create(SystemSettingsRequest request);

  SystemSettings findSettings(Long id);
}
