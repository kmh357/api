package com.rest.api.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Builder
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flight_session")
public class FlightSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(nullable = false)
    private double altitude; // 현재 고도 (m)

    @Column(nullable = false)
    private double speed; // 현재 속도 (m/s)

    @Column(nullable = false)
    private double fuel; // 현재 연료 (L)

    @Column(nullable = false)
    private double positionX; // X 좌표

    @Column(nullable = false)
    private double positionY; // Y 좌표

    @Column(nullable = false)
    private double heading; // 방향 (degree, 0-360)

    @Column(nullable = false)
    private double verticalSpeed; // 수직 속도 (m/s)

    @Column(nullable = false)
    private boolean isActive; // 게임 진행 중 여부

    @Column
    private String status; // 게임 상태 (FLYING, CRASHED, LANDED, OUT_OF_FUEL)

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column(nullable = false)
    private double score; // 점수
}
