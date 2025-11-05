package com.rest.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Builder
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "aircraft")
public class Aircraft {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private double maxSpeed; // 최대 속도 (m/s)

    @Column(nullable = false)
    private double maxAltitude; // 최대 고도 (m)

    @Column(nullable = false)
    private double fuelCapacity; // 연료 용량 (L)

    @Column(nullable = false)
    private double fuelConsumptionRate; // 연료 소비율 (L/s)

    @Column(nullable = false)
    private double thrustPower; // 추진력 (N)

    @Column(nullable = false)
    private double weight; // 중량 (kg)
}
