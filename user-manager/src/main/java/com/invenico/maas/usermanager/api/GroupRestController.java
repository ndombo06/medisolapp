package com.invenico.maas.usermanager.api;

import com.invenico.maas.usermanager.dto.CreateGroupCommand;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/v1/groups")
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).CREATE_GROUP)")
    public Group create(@RequestBody CreateGroupCommand command) {
        return groupService.create(command);
    }

    @PutMapping("/v1/groups/{groupId}")
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).UPDATE_GROUP)")
    public Group update(@RequestBody CreateGroupCommand command, @PathVariable Long groupId) {
        command.setId(groupId);
        return groupService.update(command);
    }

    @DeleteMapping("/v1/groups/{groupId}")
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).DELETE_GROUP)")
    public void delete(@PathVariable Long groupId) {
        groupService.delete(groupId);
    }

}
