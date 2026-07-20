package com.transport.co2.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiCardDto {

    private String label;
    private BigDecimal value;
    private String unit;
    private BigDecimal changePercent;
}
