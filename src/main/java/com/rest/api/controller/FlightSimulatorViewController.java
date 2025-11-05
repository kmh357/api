package com.rest.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FlightSimulatorViewController {

    @GetMapping("/flight-simulator")
    public String flightSimulator() {
        return "flight-simulator";
    }
}
