package com.invenico.maas.members.impl;

import static java.util.Objects.isNull;

import com.invenico.maas.members.dto.request.SystemSettingsRequest;
import com.invenico.maas.members.model.SystemSettings;
import com.invenico.maas.members.repository.SystemSettingsRepository;
import com.invenico.maas.members.service.SystemSettingsService;
import org.springframework.stereotype.Service;

@Service
public class SystemSettingsServiceImpl implements SystemSettingsService {

  private final SystemSettingsRepository systemSettingsRepository;

  public SystemSettingsServiceImpl(SystemSettingsRepository systemSettingsRepository) {
    this.systemSettingsRepository = systemSettingsRepository;
  }

  @Override
  public SystemSettings create(SystemSettingsRequest request) {
    return null;
  }

  @Override
  public SystemSettings findSettings(Long id) {

    if (isNull(id)) {
      return systemSettingsRepository.findAll()
          .stream()
          .findFirst()
          .orElse(new SystemSettings());

    }
    return systemSettingsRepository.findById(id)
        .orElse(new SystemSettings());
  }
}
