package com.invenico.maas.usermanager.api;

import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/groups")
public class GroupRestController {

    private final GroupService groupService;

    @GetMapping("/all")
    public List<Group> getAllGroups() {
        return groupService.findAllGroups();
    }
}
