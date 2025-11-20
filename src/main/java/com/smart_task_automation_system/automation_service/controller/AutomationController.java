package com.smart_task_automation_system.automation_service.controller;

import com.smart_task_automation_system.automation_service.dto.AutomationRunResponse;
import com.smart_task_automation_system.automation_service.dto.HealthResponseDto;
import com.smart_task_automation_system.automation_service.service.AutomationService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/automation")
public class AutomationController {

    private final AutomationService automationService;

    @GetMapping("/run-once")
    public ResponseEntity<AutomationRunResponse> runOnce() {
        return ResponseEntity.ok(automationService.runOnce());
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponseDto> health() {
        return ResponseEntity.ok(
                new HealthResponseDto("Automation Service is running")
        );
    }



}
