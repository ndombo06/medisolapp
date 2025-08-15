package com.invenico.maas.members.impl;

import com.invenico.maas.members.dto.request.SystemConfigsRequest;
import com.invenico.maas.members.model.SystemConfigs;
import com.invenico.maas.members.repository.SystemConfigsRepository;
import com.invenico.maas.members.service.SystemConfigsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemConfigsServiceImpl implements SystemConfigsService {

    private final SystemConfigsRepository systemConfigsRepository;

    public SystemConfigsServiceImpl(SystemConfigsRepository systemConfigsRepository) {
        this.systemConfigsRepository = systemConfigsRepository;
    }

    @Override
    public SystemConfigs create(SystemConfigsRequest request) {

        final SystemConfigs systemConfigs = systemConfigsRepository.findByParameter(request.getParameter())
                .orElse(new SystemConfigs());

        systemConfigs.setParameter(request.getParameter());
        systemConfigs.setValue(request.getValue());

        return systemConfigsRepository.save(systemConfigs);
    }

    @Override
    public SystemConfigs findConfigById(Long id) {
        return systemConfigsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("System configs not found"));
    }

    @Override
    public List<SystemConfigs> findAll() {
        return systemConfigsRepository.findAll();
    }
}
