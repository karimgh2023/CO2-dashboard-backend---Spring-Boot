package com.transport.co2.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.dto.ShiftCoefficientRequest;
import com.transport.co2.dto.ShiftCoefficientResponse;
import com.transport.co2.dto.VehicleEmissionFactorRequest;
import com.transport.co2.dto.VehicleEmissionFactorResponse;
import com.transport.co2.repository.ShiftCoefficientRepository;
import com.transport.co2.repository.VehicleEmissionFactorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminCo2Service {

    private final VehicleEmissionFactorRepository vehicleEmissionFactorRepository;
    private final ShiftCoefficientRepository shiftCoefficientRepository;

    @Transactional(readOnly = true)
    public List<VehicleEmissionFactorResponse> listVehicleFactors() {
        return vehicleEmissionFactorRepository.findAll().stream()
                .map(this::toVehicleFactorResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VehicleEmissionFactorResponse createVehicleFactor(VehicleEmissionFactorRequest request) {
        vehicleEmissionFactorRepository.findByVehicleType(request.getVehicleType())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Un facteur existe deja pour " + request.getVehicleType());
                });
        VehicleEmissionFactor factor = VehicleEmissionFactor.builder()
                .vehicleType(request.getVehicleType())
                .co2FactorKgPerKm(request.getCo2FactorKgPerKm())
                .active(request.isActive())
                .build();
        return toVehicleFactorResponse(vehicleEmissionFactorRepository.save(factor));
    }

    @Transactional
    public VehicleEmissionFactorResponse updateVehicleFactor(Long id, VehicleEmissionFactorRequest request) {
        VehicleEmissionFactor factor = vehicleEmissionFactorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Facteur vehicule introuvable: " + id));
        factor.setVehicleType(request.getVehicleType());
        factor.setCo2FactorKgPerKm(request.getCo2FactorKgPerKm());
        factor.setActive(request.isActive());
        return toVehicleFactorResponse(vehicleEmissionFactorRepository.save(factor));
    }

    @Transactional
    public void deactivateVehicleFactor(Long id) {
        VehicleEmissionFactor factor = vehicleEmissionFactorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Facteur vehicule introuvable: " + id));
        factor.setActive(false);
        vehicleEmissionFactorRepository.save(factor);
    }

    @Transactional(readOnly = true)
    public List<ShiftCoefficientResponse> listShiftCoefficients() {
        return shiftCoefficientRepository.findAll().stream()
                .map(this::toShiftCoefficientResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ShiftCoefficientResponse updateShiftCoefficient(Long id, ShiftCoefficientRequest request) {
        ShiftCoefficient coefficient = shiftCoefficientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Coefficient shift introuvable: " + id));
        applyShiftCoefficient(coefficient, request);
        return toShiftCoefficientResponse(shiftCoefficientRepository.save(coefficient));
    }

    @Transactional
    public ShiftCoefficientResponse createShiftCoefficient(ShiftCoefficientRequest request) {
        shiftCoefficientRepository.findByShift(request.getShift())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Un coefficient existe deja pour " + request.getShift());
                });
        ShiftCoefficient coefficient = ShiftCoefficient.builder().shift(request.getShift()).build();
        applyShiftCoefficient(coefficient, request);
        return toShiftCoefficientResponse(shiftCoefficientRepository.save(coefficient));
    }

    private void applyShiftCoefficient(ShiftCoefficient coefficient, ShiftCoefficientRequest request) {
        coefficient.setShift(request.getShift());
        coefficient.setTrafficCondition(request.getTrafficCondition());
        coefficient.setCoefficient(request.getCoefficient());
        coefficient.setCoefficientMin(request.getCoefficientMin());
        coefficient.setCoefficientMax(request.getCoefficientMax());
    }

    private VehicleEmissionFactorResponse toVehicleFactorResponse(VehicleEmissionFactor factor) {
        VehicleType type = factor.getVehicleType();
        return VehicleEmissionFactorResponse.builder()
                .id(factor.getId())
                .vehicleType(type)
                .vehicleTypeLabel(type.getLabel())
                .co2FactorKgPerKm(factor.getCo2FactorKgPerKm())
                .active(factor.isActive())
                .build();
    }

    private ShiftCoefficientResponse toShiftCoefficientResponse(ShiftCoefficient coefficient) {
        Shift shift = coefficient.getShift();
        return ShiftCoefficientResponse.builder()
                .id(coefficient.getId())
                .shift(shift)
                .shiftLabel(shift.getLabel())
                .trafficCondition(coefficient.getTrafficCondition())
                .coefficient(coefficient.getCoefficient())
                .coefficientMin(coefficient.getCoefficientMin())
                .coefficientMax(coefficient.getCoefficientMax())
                .build();
    }
}
