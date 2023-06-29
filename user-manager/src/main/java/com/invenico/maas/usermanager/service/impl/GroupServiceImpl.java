package com.invenico.maas.usermanager.service.impl;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.service.GroupService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;

    public GroupServiceImpl(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @Override
    public List<Group> findAllGroups() {
        return groupRepository.findAll();
    }

    @Override
    public Group findByName(String name) {
        return groupRepository.findByName(name)
                .orElseThrow(() -> new RecordNotFoundException("Group not found"));
    }
}
