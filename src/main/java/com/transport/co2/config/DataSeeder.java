package com.transport.co2.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.transport.co2.domain.entity.Agency;
import com.transport.co2.domain.entity.Circuit;
import com.transport.co2.domain.entity.Planning;
import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.entity.Vehicle;
import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;
import com.transport.co2.repository.AgencyRepository;
import com.transport.co2.repository.CircuitRepository;
import com.transport.co2.repository.PlanningRepository;
import com.transport.co2.repository.ShiftCoefficientRepository;
import com.transport.co2.repository.VehicleEmissionFactorRepository;
import com.transport.co2.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final AgencyRepository agencyRepository;
    private final CircuitRepository circuitRepository;
    private final VehicleRepository vehicleRepository;
    private final PlanningRepository planningRepository;
    private final VehicleEmissionFactorRepository vehicleEmissionFactorRepository;
    private final ShiftCoefficientRepository shiftCoefficientRepository;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            if (agencyRepository.count() > 0) {
                return;
            }

            seedEmissionParameters();

            Agency sousse = agencyRepository.save(Agency.builder().name("Sousse").build());
            Agency monastir = agencyRepository.save(Agency.builder().name("Monastir").build());
            Agency mahdia = agencyRepository.save(Agency.builder().name("Mahdia").build());
            Agency gabes = agencyRepository.save(Agency.builder().name("Gabes").build());
            Agency kairouan = agencyRepository.save(Agency.builder().name("Kairouan").build());

            Circuit circuit1 = saveCircuit(sousse, "Sousse - Sahline - Usine", new BigDecimal("18.50"), 12);
            Circuit circuit2 = saveCircuit(sousse, "Sousse - Kantaoui", new BigDecimal("12.30"), 8);
            Circuit circuit3 = saveCircuit(monastir, "Monastir - Aeroport", new BigDecimal("15.00"), 10);
            Circuit circuit4 = saveCircuit(mahdia, "Mahdia - Zone Industrielle", new BigDecimal("22.40"), 14);
            Circuit circuit5 = saveCircuit(gabes, "Gabes - Port", new BigDecimal("9.80"), 6);
            Circuit circuit6 = saveCircuit(kairouan, "Kairouan - Usine Nord", new BigDecimal("16.70"), 9);

            List<Circuit> circuits = Arrays.asList(circuit1, circuit2, circuit3, circuit4, circuit5, circuit6);

            vehicleRepository.save(Vehicle.builder()
                    .registrationNumber("TN-1234-AB")
                    .vehicleType(VehicleType.BUS_35)
                    .maxCapacity(35)
                    .agency(sousse)
                    .build());
            vehicleRepository.save(Vehicle.builder()
                    .registrationNumber("TN-5678-CD")
                    .vehicleType(VehicleType.BUS_50)
                    .maxCapacity(50)
                    .agency(sousse)
                    .build());

            LocalDate start = LocalDate.of(2024, 12, 1);
            LocalDate end = LocalDate.of(2025, 5, 31);
            Shift[] shifts = Shift.values();
            VehicleType[] vehicleTypes = VehicleType.values();
            ThreadLocalRandom random = ThreadLocalRandom.current();

            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                if (date.getDayOfWeek().getValue() > 5) {
                    continue;
                }
                for (int i = 0; i < 3; i++) {
                    Circuit circuit = circuits.get(random.nextInt(circuits.size()));
                    VehicleType vehicleType = vehicleTypes[random.nextInt(vehicleTypes.length)];
                    int capacity = vehicleType.getDefaultCapacity();
                    int minEmployees = (int) (capacity * 0.5);
                    int employees = minEmployees + random.nextInt(capacity + 1 - minEmployees);
                    Shift shift = shifts[random.nextInt(shifts.length)];

                    planningRepository.save(Planning.builder()
                            .planningDate(date)
                            .shift(shift)
                            .agency(circuit.getAgency())
                            .circuit(circuit)
                            .vehicleType(vehicleType)
                            .employeeCount(employees)
                            .durationMinutes(35 + random.nextInt(40))
                            .build());
                }
            }
        };
    }

    private void seedEmissionParameters() {
        vehicleEmissionFactorRepository.save(VehicleEmissionFactor.builder()
                .vehicleType(VehicleType.BUS_35)
                .co2FactorKgPerKm(new BigDecimal("1.15"))
                .active(true)
                .build());
        vehicleEmissionFactorRepository.save(VehicleEmissionFactor.builder()
                .vehicleType(VehicleType.BUS_50)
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
                .shift(Shift.AFTERNOON)
                .trafficCondition(Shift.AFTERNOON.getTrafficCondition())
                .coefficient(new BigDecimal("1.125"))
                .coefficientMin(new BigDecimal("1.10"))
                .coefficientMax(new BigDecimal("1.15"))
                .build());
        shiftCoefficientRepository.save(ShiftCoefficient.builder()
                .shift(Shift.MORNING)
                .trafficCondition(Shift.MORNING.getTrafficCondition())
                .coefficient(new BigDecimal("1.325"))
                .coefficientMin(new BigDecimal("1.25"))
                .coefficientMax(new BigDecimal("1.40"))
                .build());
    }

    private Circuit saveCircuit(Agency agency, String name, BigDecimal distanceKm, int stations) {
        return circuitRepository.save(Circuit.builder()
                .name(name)
                .totalDistanceKm(distanceKm)
                .stationCount(stations)
                .agency(agency)
                .build());
    }
}
