package com.transport.co2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.co2.domain.entity.VehicleEmissionFactor;
import com.transport.co2.domain.enums.VehicleType;

public interface VehicleEmissionFactorRepository extends JpaRepository<VehicleEmissionFactor, Long> {

    Optional<VehicleEmissionFactor> findByVehicleTypeAndActiveTrue(VehicleType vehicleType);

    Optional<VehicleEmissionFactor> findByVehicleType(VehicleType vehicleType);
}
