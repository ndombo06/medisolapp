package com.invenico.maas.usermanager.dto;

import lombok.Data;

import java.util.Set;

@Data
public class CreatePermissionsRequest {

    Set<String> permissions;

}
