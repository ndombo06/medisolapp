package com.invenico.maas.usermanager.service;


import com.invenico.maas.usermanager.dto.CreateGroupCommand;
import com.invenico.maas.usermanager.model.Group;

import java.util.List;

public interface GroupService {
    List<Group> findAllGroups();

    Group findByName(String name);

    Group create(CreateGroupCommand command);

    Group update(CreateGroupCommand command);

    void delete(Long groupId);
}
