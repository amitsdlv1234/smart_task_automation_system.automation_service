package com.smart_task_automation_system.automation_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor   // creates constructor(String status)
@NoArgsConstructor    // creates constructor()
public class HealthResponseDto {
    private String status;
}
