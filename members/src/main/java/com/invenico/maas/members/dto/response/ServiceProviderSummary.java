package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.model.Address;
import lombok.Data;

@Data
public class ServiceProviderSummary {
    private String name;
    private Address physicalAddress;
}