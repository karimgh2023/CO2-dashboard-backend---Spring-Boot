package com.transport.co2.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.transport.co2.dto.ShiftCoefficientRequest;
import com.transport.co2.dto.ShiftCoefficientResponse;
import com.transport.co2.dto.VehicleEmissionFactorRequest;
import com.transport.co2.dto.VehicleEmissionFactorResponse;
import com.transport.co2.service.AdminCo2Service;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/co2")
@RequiredArgsConstructor
public class AdminCo2Controller {

    private final AdminCo2Service adminCo2Service;

    @GetMapping("/vehicle-factors")
    public List<VehicleEmissionFactorResponse> listVehicleFactors() {
        return adminCo2Service.listVehicleFactors();
    }

    @PostMapping("/vehicle-factors")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleEmissionFactorResponse createVehicleFactor(
            @Valid @RequestBody VehicleEmissionFactorRequest request) {
        return adminCo2Service.createVehicleFactor(request);
    }

    @PutMapping("/vehicle-factors/{id}")
    public VehicleEmissionFactorResponse updateVehicleFactor(
            @PathVariable Long id,
            @Valid @RequestBody VehicleEmissionFactorRequest request) {
        return adminCo2Service.updateVehicleFactor(id, request);
    }

    @DeleteMapping("/vehicle-factors/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateVehicleFactor(@PathVariable Long id) {
        adminCo2Service.deactivateVehicleFactor(id);
    }

    @GetMapping("/shift-coefficients")
    public List<ShiftCoefficientResponse> listShiftCoefficients() {
        return adminCo2Service.listShiftCoefficients();
    }

    @PostMapping("/shift-coefficients")
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftCoefficientResponse createShiftCoefficient(
            @Valid @RequestBody ShiftCoefficientRequest request) {
        return adminCo2Service.createShiftCoefficient(request);
    }

    @PutMapping("/shift-coefficients/{id}")
    public ShiftCoefficientResponse updateShiftCoefficient(
            @PathVariable Long id,
            @Valid @RequestBody ShiftCoefficientRequest request) {
        return adminCo2Service.updateShiftCoefficient(id, request);
    }
}
