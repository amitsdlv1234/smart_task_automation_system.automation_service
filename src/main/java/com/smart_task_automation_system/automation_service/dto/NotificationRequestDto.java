package com.smart_task_automation_system.automation_service.dto;

import lombok.Data;

@Data
public class NotificationRequestDto {

    private String to;
    private String subject;
    private String message;
    private String type;  // EMAIL or LOG
}
