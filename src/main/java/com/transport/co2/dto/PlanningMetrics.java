package com.transport.co2.dto;

import java.math.BigDecimal;

import com.transport.co2.domain.entity.Planning;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlanningMetrics {

    private final Planning planning;
    private final BigDecimal distanceKm;
    private final BigDecimal co2Kg;
    private final BigDecimal fillRatePercent;
    private final BigDecimal co2PerEmployeeKg;
    private final BigDecimal efficiencyScore;
}
