package com.transport.co2.dto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.transport.co2.domain.enums.Shift;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShiftCoefficientRequest {

    @NotNull
    private Shift shift;

    @NotBlank
    private String trafficCondition;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal coefficient;

    private BigDecimal coefficientMin;
    private BigDecimal coefficientMax;
}
