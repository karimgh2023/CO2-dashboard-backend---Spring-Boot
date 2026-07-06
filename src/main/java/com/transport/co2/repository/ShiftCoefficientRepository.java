package com.transport.co2.repository;

import com.transport.co2.domain.entity.ShiftCoefficient;
import com.transport.co2.domain.enums.Shift;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftCoefficientRepository extends JpaRepository<ShiftCoefficient, Long> {

    Optional<ShiftCoefficient> findByShift(Shift shift);
}
