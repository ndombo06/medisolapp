package com.invenico.maas.usermanager.service;



import com.invenico.maas.usermanager.model.Group;

import java.util.List;

public interface GroupService {
    List<Group> findAllGroups();

    Group findByName(String name);
}
