package com.transport.co2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.co2.domain.entity.Agency;

public interface AgencyRepository extends JpaRepository<Agency, Long> {
}
