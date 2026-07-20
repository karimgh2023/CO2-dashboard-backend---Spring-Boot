package com.transport.co2.dto;

import java.math.BigDecimal;

import com.transport.co2.domain.enums.Shift;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftCoefficientResponse {

    private Long id;
    private Shift shift;
    private String shiftLabel;
    private String trafficCondition;
    private BigDecimal coefficient;
    private BigDecimal coefficientMin;
    private BigDecimal coefficientMax;
}
