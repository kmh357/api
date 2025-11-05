package com.rest.api.config;

import com.rest.api.entity.Aircraft;
import com.rest.api.repo.AircraftJpaRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AircraftJpaRepo aircraftJpaRepo;

    @Override
    public void run(String... args) throws Exception {
        // 항공기 데이터가 없으면 초기 데이터 생성
        if (aircraftJpaRepo.count() == 0) {
            initializeAircraftData();
        }
    }

    private void initializeAircraftData() {
        // 경비행기 - 초보자용
        Aircraft cessna = Aircraft.builder()
                .name("Cessna 172")
                .maxSpeed(70.0) // 70 m/s (약 252 km/h)
                .maxAltitude(4200.0) // 4,200 m
                .fuelCapacity(212.0) // 212 L
                .fuelConsumptionRate(0.15) // 0.15 L/s
                .thrustPower(5000.0) // 5,000 N
                .weight(1100.0) // 1,100 kg
                .build();

        // 전투기 - 고급 플레이어용
        Aircraft fighter = Aircraft.builder()
                .name("F-16 Fighting Falcon")
                .maxSpeed(600.0) // 600 m/s (약 2,160 km/h)
                .maxAltitude(15000.0) // 15,000 m
                .fuelCapacity(3200.0) // 3,200 L
                .fuelConsumptionRate(2.5) // 2.5 L/s
                .thrustPower(130000.0) // 130,000 N
                .weight(8500.0) // 8,500 kg
                .build();

        // 여객기 - 중급 플레이어용
        Aircraft airliner = Aircraft.builder()
                .name("Boeing 737")
                .maxSpeed(250.0) // 250 m/s (약 900 km/h)
                .maxAltitude(12500.0) // 12,500 m
                .fuelCapacity(26000.0) // 26,000 L
                .fuelConsumptionRate(1.2) // 1.2 L/s
                .thrustPower(120000.0) // 120,000 N
                .weight(70000.0) // 70,000 kg
                .build();

        aircraftJpaRepo.save(cessna);
        aircraftJpaRepo.save(fighter);
        aircraftJpaRepo.save(airliner);

        System.out.println("✈️ Aircraft data initialized successfully!");
    }
}
