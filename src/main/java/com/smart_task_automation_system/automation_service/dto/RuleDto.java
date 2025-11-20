package com.smart_task_automation_system.automation_service.dto;

import lombok.Data;

@Data
public class RuleDto {
    private Long id;
    private String name;
    private String conditionType;
    private Integer conditionValue;
    private String actionType;
    private String actionPayload;
    private boolean enabled;
}
