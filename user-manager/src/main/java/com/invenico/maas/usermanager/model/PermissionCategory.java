package com.invenico.maas.usermanager.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class PermissionCategory {

    private String category;

    public PermissionCategory(String category) {
        this.category = category;
    }

    public PermissionCategory() {
    }
}
