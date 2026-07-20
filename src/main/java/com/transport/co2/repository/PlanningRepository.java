package com.transport.co2.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.transport.co2.domain.entity.Planning;
import com.transport.co2.domain.enums.Shift;
import com.transport.co2.domain.enums.VehicleType;

public interface PlanningRepository extends JpaRepository<Planning, Long> {

    @Query("SELECT p FROM Planning p "
            + "JOIN FETCH p.agency "
            + "JOIN FETCH p.circuit "
            + "WHERE p.planningDate BETWEEN :startDate AND :endDate "
            + "AND (:agencyId IS NULL OR p.agency.id = :agencyId) "
            + "AND (:circuitId IS NULL OR p.circuit.id = :circuitId) "
            + "AND (:vehicleType IS NULL OR p.vehicleType = :vehicleType) "
            + "AND (:shift IS NULL OR p.shift = :shift)")
    List<Planning> findFiltered(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("agencyId") Long agencyId,
            @Param("circuitId") Long circuitId,
            @Param("vehicleType") VehicleType vehicleType,
            @Param("shift") Shift shift);
}
