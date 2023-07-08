package com.invenico.maas.members.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class Address {

    private String street;

    private String suburb;

    private String city;
}
