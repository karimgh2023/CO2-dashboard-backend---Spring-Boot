package com.transport.co2.dto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.transport.co2.domain.enums.VehicleType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleEmissionFactorRequest {

    @NotNull
    private VehicleType vehicleType;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal co2FactorKgPerKm;

    private boolean active = true;
}
