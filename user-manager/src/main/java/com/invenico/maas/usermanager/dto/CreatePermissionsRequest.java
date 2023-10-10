package com.invenico.maas.usermanager.dto;

import com.invenico.maas.usermanager.model.SystemPermissions;
import java.util.Set;
import lombok.Data;

@Data
public class CreatePermissionsRequest {

    Set<SystemPermissions> permissions;

}
