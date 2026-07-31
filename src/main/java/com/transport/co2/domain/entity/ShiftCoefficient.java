package com.transport.co2.domain.entity;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.transport.co2.domain.enums.Shift;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "co2_shift_coefficient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftCoefficient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private Shift shift;

    @Column(name = "traffic_condition", nullable = false)
    private String trafficCondition;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal coefficient;

    @Column(name = "coefficient_min", precision = 6, scale = 2)
    private BigDecimal coefficientMin;

    @Column(name = "coefficient_max", precision = 6, scale = 2)
    private BigDecimal coefficientMax;
}
