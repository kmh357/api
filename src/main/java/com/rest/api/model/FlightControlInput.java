package com.rest.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FlightControlInput {
    private double throttle; // 스로틀 (0.0 ~ 1.0)
    private double pitch; // 피치 (-1.0 ~ 1.0, 양수는 상승)
    private double yaw; // 요 (-1.0 ~ 1.0, 좌우 회전)
    private double timeDelta; // 시간 간격 (초)
}
