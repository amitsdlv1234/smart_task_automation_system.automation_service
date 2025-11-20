package com.smart_task_automation_system.automation_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AutomationRunResponse {
    private String message;
    private int rules;
}
