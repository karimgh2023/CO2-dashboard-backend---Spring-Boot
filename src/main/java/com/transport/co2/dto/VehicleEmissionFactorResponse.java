package com.transport.co2.dto;

import com.transport.co2.domain.enums.VehicleType;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleEmissionFactorResponse {

    private Long id;
    private VehicleType vehicleType;
    private String vehicleTypeLabel;
    private BigDecimal co2FactorKgPerKm;
    private boolean active;
}
