package com.invenico.maas.usermanager.dto;

import com.invenico.maas.usermanager.model.PermissionCategory;
import com.invenico.maas.usermanager.model.UserPermission;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.nonNull;

@Data
public class UserPermissionResponse {

    private String category;

    private List<UserPermission> permissions;

    public UserPermissionResponse(PermissionCategory permissionCategory, List<UserPermission> permissions) {
        this.category = nonNull(permissionCategory) ? permissionCategory.getCategory() : "";
        this.permissions = permissions;
    }

    public static List<UserPermissionResponse> mapToDto(List<UserPermission> permissions) {
        if (!CollectionUtils.isEmpty(permissions)) {
            return permissions.stream()
                    .collect(Collectors.groupingBy(UserPermission::getCategory))
                    .entrySet()
                    .stream()
                    .map((permissionCategoryListEntry ->
                            new UserPermissionResponse(permissionCategoryListEntry.getKey(),
                                    permissionCategoryListEntry.getValue())))
                    .collect(Collectors.toList());

        }
        return new ArrayList<>();
    }
}
