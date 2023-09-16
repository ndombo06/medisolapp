package com.invenico.maas.members.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@Entity
@Table(name = "member_waiting_period")
public class MemberWaitingPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "member_id")
    private Long member;

    @Column(name = "dependent_id")
    private Long dependent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "benefit_id")
    private Benefit benefit;


}
