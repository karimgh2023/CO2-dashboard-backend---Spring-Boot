package com.transport.co2.dto;

import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@Builder
public class DashboardFilterRequest {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private Long agencyId;
    private Long circuitId;
    private VehicleType vehicleType;
    private Shift shift;

    public static DashboardFilterRequest defaultMonth(LocalDate referenceDate) {
        LocalDate start = referenceDate.withDayOfMonth(1);
        LocalDate end = referenceDate.withDayOfMonth(referenceDate.lengthOfMonth());
        return DashboardFilterRequest.builder()
                .startDate(start)
                .endDate(end)
                .build();
    }
}
