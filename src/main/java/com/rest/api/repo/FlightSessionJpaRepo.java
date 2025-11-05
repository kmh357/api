package com.rest.api.repo;

import com.rest.api.entity.FlightSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlightSessionJpaRepo extends JpaRepository<FlightSession, Long> {
    List<FlightSession> findByIsActiveTrueOrderByStartTimeDesc();
}
