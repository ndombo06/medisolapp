package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.SystemConfigsRequest;
import com.invenico.maas.members.model.SystemConfigs;

import java.util.List;

public interface SystemConfigsService {

    SystemConfigs create(SystemConfigsRequest request);

    SystemConfigs findConfigById(Long id);

    List<SystemConfigs> findAll();
}
