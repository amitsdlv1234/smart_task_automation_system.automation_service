package com.smart_task_automation_system.automation_service.scheduler;

import com.smart_task_automation_system.automation_service.dto.RuleDto;
import com.smart_task_automation_system.automation_service.service.AutomationService;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AutomationJob {

    private final AutomationService automationService;

    @Scheduled(fixedDelayString = "${automation.interval.ms}")
    public void runScheduler() {
        List<RuleDto> rules = automationService.getEnabledRules();
        rules.forEach(automationService::evaluateRule);
    }
}
