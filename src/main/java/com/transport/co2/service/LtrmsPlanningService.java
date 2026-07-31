package com.transport.co2.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transport.co2.domain.entity.DailyShiftPlanRecap;
import com.transport.co2.domain.entity.NavigationRoute;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.domain.model.TripEmissionRecord;
import com.transport.co2.dto.DashboardFilterRequest;
import com.transport.co2.repository.DailyShiftPlanRecapRepository;
import com.transport.co2.repository.NavigationRouteRepository;
import com.transport.co2.util.LtrmsDateUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LtrmsPlanningService {

    private final DailyShiftPlanRecapRepository dailyShiftPlanRecapRepository;
    private final NavigationRouteRepository navigationRouteRepository;

    @Transactional(readOnly = true)
    public List<TripEmissionRecord> findTripRecords(DashboardFilterRequest filter) {
        Shift shift = filter.getShift();
        Boolean standardBusesOnly = resolveVehicleTypeFilter(filter.getVehicleType());

        List<DailyShiftPlanRecap> recaps = dailyShiftPlanRecapRepository.findFiltered(
                LtrmsDateUtils.toDayDate(filter.getStartDate()),
                LtrmsDateUtils.toDayDate(filter.getEndDate()),
                filter.getAgencyId(),
                filter.getCircuitId(),
                shift == null ? null : shift.getShiftStart(),
                shift == null ? null : shift.getShiftEnd(),
                standardBusesOnly);

        Map<Long, NavigationRoute> routesById = navigationRouteRepository.findAll().stream()
                .collect(Collectors.toMap(NavigationRoute::getPathId, Function.identity(), (a, b) -> a));

        return recaps.stream()
                .map(recap -> toTripRecord(recap, routesById))
                .filter(record -> record.getShift() != null)
                .collect(Collectors.toList());
    }

    private Boolean resolveVehicleTypeFilter(VehicleType vehicleType) {
        if (vehicleType == null) {
            return null;
        }
        if (vehicleType == VehicleType.STANDARD_BUS) {
            return true;
        }
        if (vehicleType == VehicleType.MINI_BUS) {
            return false;
        }
        return null;
    }

    private TripEmissionRecord toTripRecord(DailyShiftPlanRecap recap, Map<Long, NavigationRoute> routesById) {
        Shift shift = Shift.fromWindow(recap.getShiftStart(), recap.getShiftEnd());
        NavigationRoute route = recap.getNavRouteId() != null
                ? routesById.get(recap.getNavRouteId())
                : null;

        BigDecimal distanceKm = BigDecimal.ZERO;
        if (route != null && route.getNumberOfKilometers() != null) {
            distanceKm = BigDecimal.valueOf(route.getNumberOfKilometers()).setScale(2, RoundingMode.HALF_UP);
        }

        return TripEmissionRecord.builder()
                .id(recap.getId())
                .tripDate(LtrmsDateUtils.fromDayDate(recap.getDaydate()))
                .shift(shift)
                .agencyId(recap.getAgencyId())
                .agencyName(recap.getAgencyName())
                .routeId(recap.getNavRouteId())
                .routeName(recap.getNavRoute())
                .distanceKm(distanceKm)
                .employeeCount(recap.getEmployeeCount())
                .standardBusCount(recap.getStandardBusCount())
                .miniBusCount(recap.getMiniBusCount())
                .build();
    }
}
