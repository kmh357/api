package com.rest.api.service;

import com.rest.api.advice.exception.CUserNotFoundException;
import com.rest.api.entity.Aircraft;
import com.rest.api.entity.FlightSession;
import com.rest.api.model.FlightControlInput;
import com.rest.api.repo.AircraftJpaRepo;
import com.rest.api.repo.FlightSessionJpaRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightSimulatorService {
    private final FlightSessionJpaRepo flightSessionJpaRepo;
    private final AircraftJpaRepo aircraftJpaRepo;

    private static final double GRAVITY = 9.81; // 중력 가속도 (m/s^2)
    private static final double AIR_DENSITY = 1.225; // 공기 밀도 (kg/m^3)
    private static final double DRAG_COEFFICIENT = 0.02; // 항력 계수

    @Transactional
    public FlightSession startNewFlight(Long aircraftId) {
        Aircraft aircraft = aircraftJpaRepo.findById(aircraftId)
                .orElseThrow(() -> new CUserNotFoundException());

        FlightSession session = FlightSession.builder()
                .aircraft(aircraft)
                .altitude(100.0) // 시작 고도 100m
                .speed(50.0) // 시작 속도 50m/s
                .fuel(aircraft.getFuelCapacity()) // 만땅
                .positionX(0.0)
                .positionY(0.0)
                .heading(0.0)
                .verticalSpeed(0.0)
                .isActive(true)
                .status("FLYING")
                .startTime(LocalDateTime.now())
                .score(0.0)
                .build();

        return flightSessionJpaRepo.save(session);
    }

    @Transactional
    public FlightSession updateFlightState(Long sessionId, FlightControlInput input) {
        FlightSession session = flightSessionJpaRepo.findById(sessionId)
                .orElseThrow(() -> new CUserNotFoundException());

        if (!session.isActive()) {
            return session;
        }

        Aircraft aircraft = session.getAircraft();
        double dt = input.getTimeDelta();

        // 연료 소비
        double fuelConsumed = aircraft.getFuelConsumptionRate() * input.getThrottle() * dt;
        double newFuel = Math.max(0, session.getFuel() - fuelConsumed);
        session.setFuel(newFuel);

        if (newFuel <= 0) {
            session.setStatus("OUT_OF_FUEL");
            session.setIsActive(false);
            session.setEndTime(LocalDateTime.now());
            return flightSessionJpaRepo.save(session);
        }

        // 추진력 계산
        double thrust = aircraft.getThrustPower() * input.getThrottle();

        // 항력 계산 (속도의 제곱에 비례)
        double drag = 0.5 * AIR_DENSITY * session.getSpeed() * session.getSpeed() * DRAG_COEFFICIENT;

        // 중력에 의한 힘
        double weight = aircraft.getWeight() * GRAVITY;

        // 양력 (pitch와 속도에 비례)
        double lift = input.getPitch() * session.getSpeed() * 50.0; // 간단한 양력 모델

        // 수평 가속도 (추진력 - 항력)
        double horizontalAcceleration = (thrust - drag) / aircraft.getWeight();

        // 새로운 속도 계산
        double newSpeed = session.getSpeed() + horizontalAcceleration * dt;
        newSpeed = Math.max(0, Math.min(newSpeed, aircraft.getMaxSpeed()));
        session.setSpeed(newSpeed);

        // 수직 가속도 (양력 - 중력)
        double verticalAcceleration = (lift - weight) / aircraft.getWeight();

        // 새로운 수직 속도
        double newVerticalSpeed = session.getVerticalSpeed() + verticalAcceleration * dt;
        session.setVerticalSpeed(newVerticalSpeed);

        // 새로운 고도
        double newAltitude = session.getAltitude() + newVerticalSpeed * dt;
        session.setAltitude(newAltitude);

        // 방향 변경
        double newHeading = session.getHeading() + input.getYaw() * 90.0 * dt;
        while (newHeading < 0) newHeading += 360;
        while (newHeading >= 360) newHeading -= 360;
        session.setHeading(newHeading);

        // 위치 업데이트
        double headingRad = Math.toRadians(newHeading);
        double newPosX = session.getPositionX() + newSpeed * Math.cos(headingRad) * dt;
        double newPosY = session.getPositionY() + newSpeed * Math.sin(headingRad) * dt;
        session.setPositionX(newPosX);
        session.setPositionY(newPosY);

        // 점수 업데이트 (거리와 시간 기반)
        double distance = Math.sqrt(newPosX * newPosX + newPosY * newPosY);
        session.setScore(distance / 10.0);

        // 충돌 감지
        if (newAltitude <= 0) {
            session.setAltitude(0);
            if (Math.abs(newVerticalSpeed) > 5.0 || newSpeed > 30.0) {
                session.setStatus("CRASHED");
            } else {
                session.setStatus("LANDED");
            }
            session.setIsActive(false);
            session.setEndTime(LocalDateTime.now());
        } else if (newAltitude > aircraft.getMaxAltitude()) {
            session.setAltitude(aircraft.getMaxAltitude());
            session.setVerticalSpeed(0);
        }

        return flightSessionJpaRepo.save(session);
    }

    @Transactional(readOnly = true)
    public FlightSession getFlightSession(Long sessionId) {
        return flightSessionJpaRepo.findById(sessionId)
                .orElseThrow(() -> new CUserNotFoundException());
    }

    @Transactional(readOnly = true)
    public List<FlightSession> getActiveSessions() {
        return flightSessionJpaRepo.findByIsActiveTrueOrderByStartTimeDesc();
    }

    @Transactional(readOnly = true)
    public List<Aircraft> getAllAircraft() {
        return aircraftJpaRepo.findAll();
    }

    @Transactional
    public void endFlight(Long sessionId) {
        FlightSession session = flightSessionJpaRepo.findById(sessionId)
                .orElseThrow(() -> new CUserNotFoundException());

        session.setIsActive(false);
        session.setEndTime(LocalDateTime.now());
        if (session.getStatus().equals("FLYING")) {
            session.setStatus("ENDED");
        }

        flightSessionJpaRepo.save(session);
    }
}
