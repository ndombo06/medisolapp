package com.invenico.maas.members.impl;

import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.model.Individual;
import com.invenico.maas.members.repository.IndividualRepository;
import com.invenico.maas.members.service.IndividualGroupService;
import org.springframework.stereotype.Service;

@Service
public class IndividualGroupServiceImpl extends ReadBaseServiceImpl<Individual> implements IndividualGroupService {

    public IndividualGroupServiceImpl(IndividualRepository individualRepository) {
        super(individualRepository);
    }

}
