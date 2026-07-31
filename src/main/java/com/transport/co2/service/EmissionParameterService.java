package com.transport.co2.service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.domain.model.TripEmissionRecord;
import com.transport.co2.dto.PlanningMetrics;
import com.transport.co2.repository.ShiftCoefficientRepository;
import com.transport.co2.repository.VehicleEmissionFactorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmissionParameterService {

    private final VehicleEmissionFactorRepository vehicleEmissionFactorRepository;
    private final ShiftCoefficientRepository shiftCoefficientRepository;
    private final Co2CalculationService co2CalculationService;

    public BigDecimal getVehicleFactor(VehicleType vehicleType) {
        Optional<VehicleEmissionFactor> factor =
                vehicleEmissionFactorRepository.findByVehicleTypeAndActiveTrue(vehicleType);
        if (!factor.isPresent()) {
            factor = vehicleEmissionFactorRepository.findByVehicleType(vehicleType);
        }
        return factor
                .map(VehicleEmissionFactor::getCo2FactorKgPerKm)
                .orElseThrow(() -> new IllegalStateException(
                        "Facteur CO2 manquant pour le type de vehicule: " + vehicleType));
    }

    public BigDecimal getShiftCoefficient(Shift shift) {
        return shiftCoefficientRepository.findByShift(shift)
                .map(ShiftCoefficient::getCoefficient)
                .orElseThrow(() -> new IllegalStateException(
                        "Coefficient shift manquant pour: " + shift));
    }

    public PlanningMetrics computeMetrics(TripEmissionRecord record) {
        return computeMetrics(record, null);
    }

    public PlanningMetrics computeMetrics(TripEmissionRecord record, VehicleType vehicleTypeFilter) {
        if (record.getShift() == null) {
            throw new IllegalArgumentException("Shift LTRMS inconnu pour l'enregistrement " + record.getId());
        }

        BigDecimal distanceKm = record.getDistanceKm();
        BigDecimal shiftCoefficient = getShiftCoefficient(record.getShift());

        int stdCount = record.getStandardBusCount();
        int miniCount = record.getMiniBusCount();
        if (vehicleTypeFilter == VehicleType.STANDARD_BUS) {
            miniCount = 0;
        } else if (vehicleTypeFilter == VehicleType.MINI_BUS) {
            stdCount = 0;
        }

        BigDecimal standardFactor = getVehicleFactor(VehicleType.STANDARD_BUS);
        BigDecimal miniFactor = getVehicleFactor(VehicleType.MINI_BUS);

        BigDecimal co2Kg = co2CalculationService.calculateCo2KgMultiBus(
                distanceKm,
                shiftCoefficient,
                stdCount,
                standardFactor,
                miniCount,
                miniFactor);

        int capacity = stdCount * VehicleType.STANDARD_BUS.getDefaultCapacity()
                + miniCount * VehicleType.MINI_BUS.getDefaultCapacity();
        if (capacity <= 0) {
            capacity = record.getTotalCapacity();
        }

        BigDecimal fillRate = capacity > 0
                ? co2CalculationService.calculateFillRatePercent(record.getEmployeeCount(), capacity)
                : BigDecimal.ZERO;

        BigDecimal co2PerEmployee = record.getEmployeeCount() > 0
                ? co2CalculationService.calculateCo2PerEmployee(co2Kg, record.getEmployeeCount())
                : BigDecimal.ZERO;

        BigDecimal durationHours = co2CalculationService.minutesToHours(record.getShift().getDurationMinutes());
        BigDecimal efficiencyScore = co2Kg.compareTo(BigDecimal.ZERO) > 0
                ? co2CalculationService.calculateEfficiencyScore(fillRate, co2Kg, durationHours)
                : BigDecimal.ZERO;

        return new PlanningMetrics(
                record,
                distanceKm,
                co2Kg,
                fillRate,
                co2PerEmployee,
                efficiencyScore);
    }

    public Map<VehicleType, BigDecimal> getAllVehicleFactors() {
        Map<VehicleType, BigDecimal> factors = new EnumMap<>(VehicleType.class);
        for (VehicleEmissionFactor factor : vehicleEmissionFactorRepository.findAll()) {
            factors.put(factor.getVehicleType(), factor.getCo2FactorKgPerKm());
        }
        return factors;
    }

    public Map<Shift, BigDecimal> getAllShiftCoefficients() {
        Map<Shift, BigDecimal> coefficients = new EnumMap<>(Shift.class);
        for (ShiftCoefficient coefficient : shiftCoefficientRepository.findAll()) {
            coefficients.put(coefficient.getShift(), coefficient.getCoefficient());
        }
        return coefficients;
    }
}
