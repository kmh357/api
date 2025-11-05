package com.rest.api.repo;

import com.rest.api.entity.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AircraftJpaRepo extends JpaRepository<Aircraft, Long> {
}
