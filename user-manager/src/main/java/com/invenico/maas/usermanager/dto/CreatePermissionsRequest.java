package com.invenico.maas.usermanager.dto;

import com.invenico.maas.usermanager.model.SystemPermissions;
import lombok.Data;

import java.util.Set;

@Data
public class CreatePermissionsRequest {

    Set<SystemPermissions> permissions;

}
