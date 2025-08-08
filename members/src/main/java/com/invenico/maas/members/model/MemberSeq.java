package com.invenico.maas.members.model;

import jakarta.persistence.*;

/*
The class is being used when generating the membership number
 */
@Entity
@Table(name = "member_seq")
public class MemberSeq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
