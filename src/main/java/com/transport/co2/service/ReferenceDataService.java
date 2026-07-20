package com.transport.co2.service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transport.co2.domain.entity.Agency;
import com.transport.co2.domain.entity.Circuit;
import com.transport.co2.dto.AgencyResponse;
import com.transport.co2.dto.CircuitResponse;
import com.transport.co2.repository.AgencyRepository;
import com.transport.co2.repository.CircuitRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReferenceDataService {

    private final AgencyRepository agencyRepository;
    private final CircuitRepository circuitRepository;

    @Transactional(readOnly = true)
    public List<AgencyResponse> listAgencies() {
        return agencyRepository.findAll().stream()
                .sorted(Comparator.comparing(Agency::getName))
                .map(agency -> AgencyResponse.builder()
                        .id(agency.getId())
                        .name(agency.getName())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CircuitResponse> listCircuits(Long agencyId) {
        List<Circuit> circuits = agencyId == null
                ? circuitRepository.findAll()
                : circuitRepository.findByAgencyId(agencyId);
        return circuits.stream()
                .sorted(Comparator.comparing(Circuit::getName))
                .map(circuit -> CircuitResponse.builder()
                        .id(circuit.getId())
                        .name(circuit.getName())
                        .agencyId(circuit.getAgency().getId())
                        .agencyName(circuit.getAgency().getName())
                        .totalDistanceKm(circuit.getTotalDistanceKm())
                        .build())
                .collect(Collectors.toList());
    }
}
