package com.transport.co2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.transport.co2.domain.entity.Agency;

public interface AgencyRepository extends JpaRepository<Agency, Long> {

    @Query("SELECT a FROM Agency a WHERE a.deleted IS NULL OR a.deleted = false ORDER BY a.name")
    List<Agency> findAllActive();
}
