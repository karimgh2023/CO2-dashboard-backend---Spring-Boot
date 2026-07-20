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
public class CircuitResponse {

    private Long id;
    private String name;
    private Long agencyId;
    private String agencyName;
    private BigDecimal totalDistanceKm;
}
