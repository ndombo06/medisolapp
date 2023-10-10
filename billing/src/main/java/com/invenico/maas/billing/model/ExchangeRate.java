package com.invenico.maas.billing.model;

import com.invenico.maas.members.enums.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
