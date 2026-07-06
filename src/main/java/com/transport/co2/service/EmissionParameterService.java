package com.transport.co2.service;

import com.transport.co2.domain.entity.Planning;
import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.dto.PlanningMetrics;
import com.transport.co2.repository.ShiftCoefficientRepository;
import com.transport.co2.repository.VehicleEmissionFactorRepository;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    public PlanningMetrics computeMetrics(Planning planning) {
        BigDecimal distanceKm = planning.getCircuit().getTotalDistanceKm();
        BigDecimal vehicleFactor = getVehicleFactor(planning.getVehicleType());
        BigDecimal shiftCoefficient = getShiftCoefficient(planning.getShift());
        int capacity = planning.getVehicleType().getDefaultCapacity();

        BigDecimal co2Kg = co2CalculationService.calculateCo2Kg(distanceKm, vehicleFactor, shiftCoefficient);
        BigDecimal fillRate = co2CalculationService.calculateFillRatePercent(planning.getEmployeeCount(), capacity);
        BigDecimal co2PerEmployee = co2CalculationService.calculateCo2PerEmployee(co2Kg, planning.getEmployeeCount());
        BigDecimal durationHours = co2CalculationService.minutesToHours(planning.getDurationMinutes());
        BigDecimal efficiencyScore = co2CalculationService.calculateEfficiencyScore(fillRate, co2Kg, durationHours);

        return new PlanningMetrics(
                planning,
                distanceKm,
                co2Kg,
                fillRate,
                co2PerEmployee,
                efficiencyScore);
    }

    public Map<VehicleType, BigDecimal> getAllVehicleFactors() {
        Map<VehicleType, BigDecimal> factors = new EnumMap<VehicleType, BigDecimal>(VehicleType.class);
        for (VehicleEmissionFactor factor : vehicleEmissionFactorRepository.findAll()) {
            factors.put(factor.getVehicleType(), factor.getCo2FactorKgPerKm());
        }
        return factors;
    }

    public Map<Shift, BigDecimal> getAllShiftCoefficients() {
        Map<Shift, BigDecimal> coefficients = new EnumMap<Shift, BigDecimal>(Shift.class);
        for (ShiftCoefficient coefficient : shiftCoefficientRepository.findAll()) {
            coefficients.put(coefficient.getShift(), coefficient.getCoefficient());
        }
        return coefficients;
    }
}
