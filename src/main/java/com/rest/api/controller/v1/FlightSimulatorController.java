package com.rest.api.controller.v1;

import com.rest.api.entity.Aircraft;
import com.rest.api.entity.FlightSession;
import com.rest.api.model.FlightControlInput;
import com.rest.api.model.result.CommonResult;
import com.rest.api.model.result.ListResult;
import com.rest.api.model.result.SingleResult;
import com.rest.api.service.FlightSimulatorService;
import com.rest.api.service.ResponseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = {"Flight Simulator"})
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/flight")
public class FlightSimulatorController {

    private final FlightSimulatorService flightSimulatorService;
    private final ResponseService responseService;

    @ApiOperation(value = "Get all aircraft", notes = "모든 항공기 목록을 조회합니다.")
    @GetMapping("/aircraft")
    public ListResult<Aircraft> getAllAircraft() {
        return responseService.getListResult(flightSimulatorService.getAllAircraft());
    }

    @ApiOperation(value = "Start new flight", notes = "새로운 비행 세션을 시작합니다.")
    @PostMapping("/start")
    public SingleResult<FlightSession> startFlight(
            @ApiParam(value = "Aircraft ID", required = true) @RequestParam Long aircraftId) {
        return responseService.getSingleResult(flightSimulatorService.startNewFlight(aircraftId));
    }

    @ApiOperation(value = "Update flight state", notes = "비행 상태를 업데이트합니다.")
    @PostMapping("/{sessionId}/control")
    public SingleResult<FlightSession> controlFlight(
            @ApiParam(value = "Session ID", required = true) @PathVariable Long sessionId,
            @ApiParam(value = "Flight control input", required = true) @RequestBody FlightControlInput input) {
        return responseService.getSingleResult(flightSimulatorService.updateFlightState(sessionId, input));
    }

    @ApiOperation(value = "Get flight session", notes = "비행 세션 정보를 조회합니다.")
    @GetMapping("/{sessionId}")
    public SingleResult<FlightSession> getFlightSession(
            @ApiParam(value = "Session ID", required = true) @PathVariable Long sessionId) {
        return responseService.getSingleResult(flightSimulatorService.getFlightSession(sessionId));
    }

    @ApiOperation(value = "Get active sessions", notes = "활성화된 비행 세션 목록을 조회합니다.")
    @GetMapping("/active")
    public ListResult<FlightSession> getActiveSessions() {
        return responseService.getListResult(flightSimulatorService.getActiveSessions());
    }

    @ApiOperation(value = "End flight", notes = "비행 세션을 종료합니다.")
    @PostMapping("/{sessionId}/end")
    public CommonResult endFlight(
            @ApiParam(value = "Session ID", required = true) @PathVariable Long sessionId) {
        flightSimulatorService.endFlight(sessionId);
        return responseService.getSuccessResult();
    }
}
