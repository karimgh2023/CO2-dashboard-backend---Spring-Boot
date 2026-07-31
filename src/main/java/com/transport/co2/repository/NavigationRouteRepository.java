package com.transport.co2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.transport.co2.domain.entity.NavigationRoute;

public interface NavigationRouteRepository extends JpaRepository<NavigationRoute, Long> {

    @Query("SELECT r FROM NavigationRoute r "
            + "WHERE (r.deleted IS NULL OR r.deleted = false) "
            + "AND (:agencyId IS NULL OR r.agencyId = :agencyId) "
            + "ORDER BY r.pathReference")
    List<NavigationRoute> findActive(@Param("agencyId") Long agencyId);
}
