package com.transport.co2.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TripEmissionRecord {

    private final Long id;
    private final LocalDate tripDate;
    private final Shift shift;
    private final Long agencyId;
    private final String agencyName;
    private final Long routeId;
    private final String routeName;
    private final BigDecimal distanceKm;
    private final int employeeCount;
    private final int standardBusCount;
    private final int miniBusCount;

    public int getTotalBusCount() {
        return standardBusCount + miniBusCount;
    }

    public int getTotalCapacity() {
        return standardBusCount * VehicleType.STANDARD_BUS.getDefaultCapacity()
                + miniBusCount * VehicleType.MINI_BUS.getDefaultCapacity();
    }
}
