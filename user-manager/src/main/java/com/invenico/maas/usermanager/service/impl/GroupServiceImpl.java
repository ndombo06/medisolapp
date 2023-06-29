package com.invenico.maas.usermanager.service.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.dto.CreateGroupCommand;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.service.GroupService;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.invenico.maas.commons.BeanValidator.validate;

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

    @Override
    public Group create(CreateGroupCommand command) {
        validate(command);

        val nameExists = groupRepository.existsByNameIgnoreCase(command.getName());

        if (nameExists) {
            throw new InvalidRequestException("Group with same name already exists for the owner.");
        }

        val group = Group.fromCommand(command);

        return groupRepository.save(group);
    }

    @Override
    public Group update(CreateGroupCommand command) {
        validate(command);

        groupRepository.findByNameIgnoreCase(command.getName())
                .filter(group -> group.getId() != command.getId())
                .ifPresent(group -> {
                    throw new InvalidRequestException("Group with same name already exists for the specified owner.");
                });

        val group = groupRepository.findById(command.getId())
                .orElseThrow(() -> new RecordNotFoundException("Group not found"));

        group.update(command);

        return groupRepository.save(group);
    }

    @Override
    public void delete(Long groupId) {
        groupRepository.deleteById(groupId);
    }
}
