package com.invenico.maas.members.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Embeddable
public class BankingDetail {

    @Column(name = "bank", length = 64, nullable = false)
    private String bank;

    @Column(name = "branch", length = 64, nullable = false)
    private String branch;

    @Column(name = "branch_code", length = 64, nullable = false)
    private String branchCode;

    @Column(name = "account_type", length = 32, nullable = false)
    private String accountType;

    @Column(name = "account_number", length = 24, nullable = false)
    private String accountNumber;

    @Column(name = "account_holder", nullable = false)
    private String accountHolder;
}
