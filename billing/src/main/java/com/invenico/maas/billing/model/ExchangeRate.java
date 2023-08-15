package com.invenico.maas.billing.model;

import com.invenico.maas.members.enums.Currency;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@Entity
@Table(name = "exchange_rate")
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean defaultCurrency;

    @Column(nullable = false)
    private BigDecimal rateToDefaultCurrency;

    @Column(unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    private Currency currency;
}
