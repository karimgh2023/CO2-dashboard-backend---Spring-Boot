package com.transport.co2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.co2.domain.entity.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
