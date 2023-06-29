package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupsInitializingBean implements InitializingBean {

    private final GroupRepository groupRepository;

    @Override
    public void afterPropertiesSet() {
        Arrays.asList(SystemGroups.values()).forEach(groupName -> {

            if (groupRepository.existsByName(groupName.name())) return;

            val group = Group.builder().name(groupName.name()).build();
            groupRepository.save(group);
            log.debug("### Group created : {}", groupName);
        });
    }
}
