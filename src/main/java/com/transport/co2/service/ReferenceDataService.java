package com.transport.co2.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transport.co2.domain.entity.Agency;
import com.transport.co2.domain.entity.NavigationRoute;
import com.transport.co2.dto.AgencyResponse;
import com.transport.co2.dto.CircuitResponse;
import com.transport.co2.repository.AgencyRepository;
import com.transport.co2.repository.NavigationRouteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReferenceDataService {

    private final AgencyRepository agencyRepository;
    private final NavigationRouteRepository navigationRouteRepository;

    @Transactional(readOnly = true)
    public List<AgencyResponse> listAgencies() {
        return agencyRepository.findAllActive().stream()
                .sorted(Comparator.comparing(Agency::getName, Comparator.nullsLast(String::compareTo)))
                .map(agency -> AgencyResponse.builder()
                        .id(agency.getAgencyId())
                        .name(agency.getName())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CircuitResponse> listCircuits(Long agencyId) {
        Map<Long, String> agencyNames = agencyRepository.findAllActive().stream()
                .collect(Collectors.toMap(Agency::getAgencyId, Agency::getName, (a, b) -> a));

        return navigationRouteRepository.findActive(agencyId).stream()
                .map(route -> toCircuitResponse(route, agencyNames))
                .collect(Collectors.toList());
    }

    private CircuitResponse toCircuitResponse(NavigationRoute route, Map<Long, String> agencyNames) {
        BigDecimal distance = route.getNumberOfKilometers() != null
                ? BigDecimal.valueOf(route.getNumberOfKilometers())
                : BigDecimal.ZERO;
        String agencyName = route.getAgencyId() != null
                ? agencyNames.getOrDefault(route.getAgencyId(), "")
                : "";
        return CircuitResponse.builder()
                .id(route.getPathId())
                .name(route.getPathReference())
                .agencyId(route.getAgencyId())
                .agencyName(agencyName)
                .totalDistanceKm(distance)
                .build();
    }
}
