package com.transport.co2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.transport.co2.domain.entity.DailyShiftPlanRecap;

public interface DailyShiftPlanRecapRepository extends JpaRepository<DailyShiftPlanRecap, Long> {

    @Query("SELECT r FROM DailyShiftPlanRecap r "
            + "WHERE r.daydate BETWEEN :startDay AND :endDay "
            + "AND (r.numberOfStandardBuses > 0 OR r.numberOfMiniBuses > 0) "
            + "AND (:agencyId IS NULL OR r.agencyId = :agencyId) "
            + "AND (:routeId IS NULL OR r.navRouteId = :routeId) "
            + "AND (:shiftStart IS NULL OR r.shiftStart = :shiftStart) "
            + "AND (:shiftEnd IS NULL OR r.shiftEnd = :shiftEnd) "
            + "AND (:standardBusesOnly IS NULL OR "
            + "  (:standardBusesOnly = true AND r.numberOfStandardBuses > 0) OR "
            + "  (:standardBusesOnly = false AND r.numberOfMiniBuses > 0))")
    List<DailyShiftPlanRecap> findFiltered(
            @Param("startDay") long startDay,
            @Param("endDay") long endDay,
            @Param("agencyId") Long agencyId,
            @Param("routeId") Long routeId,
            @Param("shiftStart") String shiftStart,
            @Param("shiftEnd") String shiftEnd,
            @Param("standardBusesOnly") Boolean standardBusesOnly);
}
