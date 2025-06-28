package com.invenico.maas.members.model;

import jakarta.persistence.*;

@Entity
@Table(name = "member_seq")
public class MemberSeq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
