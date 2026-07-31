package com.transport.co2.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

@Service
public class Co2CalculationService {

    private static final MathContext MATH = new MathContext(10, RoundingMode.HALF_UP);
    private static final int DISPLAY_SCALE = 4;

    /**
     * CO2 Final = Distance x Facteur Vehicule x Coefficient Shift (kg)
     */
    public BigDecimal calculateCo2Kg(
            BigDecimal distanceKm,
            BigDecimal vehicleFactorKgPerKm,
            BigDecimal shiftCoefficient) {
        return distanceKm
                .multiply(vehicleFactorKgPerKm, MATH)
                .multiply(shiftCoefficient, MATH)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * CO2 = distance x shiftCoeff x (stdBuses x stdFactor + miniBuses x miniFactor)
     */
    public BigDecimal calculateCo2KgMultiBus(
            BigDecimal distanceKm,
            BigDecimal shiftCoefficient,
            int standardBusCount,
            BigDecimal standardFactorKgPerKm,
            int miniBusCount,
            BigDecimal miniFactorKgPerKm) {
        BigDecimal weightedFactor = standardFactorKgPerKm
                .multiply(BigDecimal.valueOf(standardBusCount), MATH)
                .add(miniFactorKgPerKm.multiply(BigDecimal.valueOf(miniBusCount), MATH), MATH);
        return distanceKm
                .multiply(weightedFactor, MATH)
                .multiply(shiftCoefficient, MATH)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Taux de remplissage = (Nombre d'employes / Capacite vehicule) x 100
     */
    public BigDecimal calculateFillRatePercent(int employeeCount, int vehicleCapacity) {
        if (vehicleCapacity <= 0) {
            throw new IllegalArgumentException("La capacite du vehicule doit etre positive");
        }
        return BigDecimal.valueOf(employeeCount)
                .multiply(BigDecimal.valueOf(100), MATH)
                .divide(BigDecimal.valueOf(vehicleCapacity), MATH)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * CO2 par employe = CO2 Total / Nombre d'employes (kg)
     */
    public BigDecimal calculateCo2PerEmployee(BigDecimal totalCo2Kg, int employeeCount) {
        if (employeeCount <= 0) {
            throw new IllegalArgumentException("Le nombre d'employes doit etre positif");
        }
        return totalCo2Kg
                .divide(BigDecimal.valueOf(employeeCount), MATH)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * CO2 moyen par km = CO2 Total / Distance totale (kg/km)
     */
    public BigDecimal calculateCo2PerKm(BigDecimal totalCo2Kg, BigDecimal totalDistanceKm) {
        if (totalDistanceKm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La distance totale doit etre positive");
        }
        return totalCo2Kg
                .divide(totalDistanceKm, MATH)
                .setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Score d'efficacite = Taux de remplissage / (CO2 x Temps)
     * Temps exprime en heures.
     */
    public BigDecimal calculateEfficiencyScore(
            BigDecimal fillRatePercent,
            BigDecimal co2Kg,
            BigDecimal durationHours) {
        if (co2Kg.compareTo(BigDecimal.ZERO) <= 0 || durationHours.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("CO2 et duree doivent etre positifs");
        }
        BigDecimal denominator = co2Kg.multiply(durationHours, MATH);
        return fillRatePercent
                .divide(denominator, MATH)
                .setScale(6, RoundingMode.HALF_UP);
    }

    public BigDecimal minutesToHours(int durationMinutes) {
        return BigDecimal.valueOf(durationMinutes)
                .divide(BigDecimal.valueOf(60), MATH);
    }
}
