package com.transport.co2.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transport.co2.dto.AgencyResponse;
import com.transport.co2.dto.CircuitResponse;
import com.transport.co2.service.ReferenceDataService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;

    @GetMapping("/agencies")
    public List<AgencyResponse> listAgencies() {
        return referenceDataService.listAgencies();
    }

    @GetMapping("/circuits")
    public List<CircuitResponse> listCircuits(
            @RequestParam(required = false) Long agencyId) {
        return referenceDataService.listCircuits(agencyId);
    }
}
