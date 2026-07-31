package com.transport.co2.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Co2CalculationServiceTest {

    private Co2CalculationService service;

    @BeforeEach
    void setUp() {
        service = new Co2CalculationService();
    }

    @Test
    void calculateCo2Kg_bus35_nightShift() {
        BigDecimal result = service.calculateCo2Kg(
                new BigDecimal("18.50"),
                new BigDecimal("1.15"),
                new BigDecimal("1.00"));

        assertThat(result).isEqualByComparingTo("21.2750");
    }

    @Test
    void calculateCo2Kg_bus50_morningRush() {
        BigDecimal result = service.calculateCo2Kg(
                new BigDecimal("18.50"),
                new BigDecimal("1.20"),
                new BigDecimal("1.325"));

        assertThat(result).isEqualByComparingTo("29.4150");
    }

    @Test
    void calculateCo2KgMultiBus_mixedFleet() {
        BigDecimal result = service.calculateCo2KgMultiBus(
                new BigDecimal("50"),
                new BigDecimal("1.125"),
                2,
                new BigDecimal("1.20"),
                1,
                new BigDecimal("0.95"));

        assertThat(result).isEqualByComparingTo("165.3750");
    }

    @Test
    void calculateFillRatePercent() {
        BigDecimal result = service.calculateFillRatePercent(26, 35);
        assertThat(result).isEqualByComparingTo("74.29");
    }

    @Test
    void calculateCo2PerEmployee() {
        BigDecimal result = service.calculateCo2PerEmployee(new BigDecimal("21.2750"), 26);
        assertThat(result).isEqualByComparingTo("0.8175");
    }

    @Test
    void calculateCo2PerKm() {
        BigDecimal result = service.calculateCo2PerKm(new BigDecimal("100"), new BigDecimal("85"));
        assertThat(result).isEqualByComparingTo("1.1765");
    }

    @Test
    void calculateEfficiencyScore() {
        BigDecimal fillRate = new BigDecimal("74.29");
        BigDecimal co2 = new BigDecimal("21.2750");
        BigDecimal durationHours = service.minutesToHours(55);

        BigDecimal score = service.calculateEfficiencyScore(fillRate, co2, durationHours);
        assertThat(score).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void calculateFillRatePercent_rejectsZeroCapacity() {
        assertThatThrownBy(() -> service.calculateFillRatePercent(10, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
