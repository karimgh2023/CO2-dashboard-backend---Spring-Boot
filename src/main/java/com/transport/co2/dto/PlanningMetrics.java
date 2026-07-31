package com.transport.co2.dto;

import java.math.BigDecimal;

import com.transport.co2.domain.model.TripEmissionRecord;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlanningMetrics {

    private final TripEmissionRecord record;
    private final BigDecimal distanceKm;
    private final BigDecimal co2Kg;
    private final BigDecimal fillRatePercent;
    private final BigDecimal co2PerEmployeeKg;
    private final BigDecimal efficiencyScore;
}
