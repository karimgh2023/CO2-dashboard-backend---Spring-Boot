package com.transport.co2.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.repository.ShiftCoefficientRepository;
import com.transport.co2.repository.VehicleEmissionFactorRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final VehicleEmissionFactorRepository vehicleEmissionFactorRepository;
    private final ShiftCoefficientRepository shiftCoefficientRepository;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            if (vehicleEmissionFactorRepository.count() == 0) {
                seedEmissionParameters();
            }
        };
    }

    private void seedEmissionParameters() {
        vehicleEmissionFactorRepository.save(VehicleEmissionFactor.builder()
                .vehicleType(VehicleType.MINI_BUS)
                .co2FactorKgPerKm(new BigDecimal("0.95"))
                .active(true)
                .build());
        vehicleEmissionFactorRepository.save(VehicleEmissionFactor.builder()
                .vehicleType(VehicleType.STANDARD_BUS)
                .co2FactorKgPerKm(new BigDecimal("1.20"))
                .active(true)
                .build());

        shiftCoefficientRepository.save(ShiftCoefficient.builder()
                .shift(Shift.NIGHT)
                .trafficCondition(Shift.NIGHT.getTrafficCondition())
                .coefficient(new BigDecimal("1.00"))
                .coefficientMin(new BigDecimal("1.00"))
                .coefficientMax(new BigDecimal("1.00"))
                .build());
        shiftCoefficientRepository.save(ShiftCoefficient.builder()
                .shift(Shift.EVENING)
                .trafficCondition(Shift.EVENING.getTrafficCondition())
                .coefficient(new BigDecimal("1.125"))
                .coefficientMin(new BigDecimal("1.10"))
                .coefficientMax(new BigDecimal("1.15"))
                .build());
        shiftCoefficientRepository.save(ShiftCoefficient.builder()
                .shift(Shift.DAY)
                .trafficCondition(Shift.DAY.getTrafficCondition())
                .coefficient(new BigDecimal("1.325"))
                .coefficientMin(new BigDecimal("1.25"))
                .coefficientMax(new BigDecimal("1.40"))
                .build());
    }
}
