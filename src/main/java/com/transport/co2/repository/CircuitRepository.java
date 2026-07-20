package com.transport.co2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.co2.domain.entity.Circuit;

public interface CircuitRepository extends JpaRepository<Circuit, Long> {

    List<Circuit> findByAgencyId(Long agencyId);
}
