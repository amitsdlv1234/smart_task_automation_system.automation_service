package com.smart_task_automation_system.automation_service.service;

import com.smart_task_automation_system.automation_service.dto.*;
import com.smart_task_automation_system.automation_service.entity.AutomationLog;
import com.smart_task_automation_system.automation_service.repository.AutomationLogRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AutomationService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final AutomationLogRepository logRepository;

    @Value("${rule.service.url}")
    private String ruleServiceUrl;

    @Value("${task.service.url}")
    private String taskServiceUrl;

    @Value("${notification.service.url}")
    private String notificationServiceUrl;

    /* ------------------ FETCH RULES ------------------ */
    public List<RuleDto> getEnabledRules() {
        String url = ruleServiceUrl + "/api/rules/enabled";
        ResponseEntity<RuleDto[]> resp = restTemplate.getForEntity(url, RuleDto[].class);
        return resp.getBody() != null ? Arrays.asList(resp.getBody()) : List.of();
    }

    /* ------------------ FETCH TASKS ------------------ */
    public List<TaskDto> getAllTasks() {
        String url = taskServiceUrl + "/api/tasks";
        ResponseEntity<TaskDto[]> resp = restTemplate.getForEntity(url, TaskDto[].class);
        return resp.getBody() != null ? Arrays.asList(resp.getBody()) : List.of();
    }

    /* ------------------ CORE RULE EVALUATION ------------------ */
    public void evaluateRule(RuleDto rule) {

        List<TaskDto> tasks = getAllTasks();

        for (TaskDto task : tasks) {
            try {
                // Check if rule conditions match
                if (!matchesCondition(task, rule)) continue;

                // Check idempotency (has this rule already triggered for this task today?)
                String today = LocalDate.now().toString();
                Optional<AutomationLog> existing =
                        logRepository.findByTaskIdAndRuleIdAndExecutionDate(task.getId(), rule.getId(), today);

                if (existing.isPresent()) continue;

                // Perform action
                executeAction(rule, task);

                // Store log
                logRepository.save(AutomationLog.builder()
                        .taskId(task.getId())
                        .ruleId(rule.getId())
                        .action(rule.getActionType())
                        .status("SUCCESS")
                        .message("Rule executed successfully")
                        .build());

            } catch (Exception ex) {

                logRepository.save(AutomationLog.builder()
                        .taskId(task.getId())
                        .ruleId(rule.getId())
                        .action(rule.getActionType())
                        .status("FAILED")
                        .message(ex.getMessage())
                        .build());
            }
        }
    }

    /* ------------------ CONDITION MATCHING ------------------ */
    private boolean matchesCondition(TaskDto task, RuleDto rule) {

        switch (rule.getConditionType()) {

            case "PENDING_FOR_DAYS":
                if (task.getCreatedAt() == null) return false;
                long daysPending = java.time.Duration.between(
                        task.getCreatedAt(), LocalDateTime.now()).toDays();
                return daysPending >= rule.getConditionValue()
                        && !"COMPLETED".equalsIgnoreCase(task.getStatus());

            case "DUE_SOON":
                if (task.getDueDate() == null) return false;
                long daysLeft = java.time.Duration.between(
                        LocalDateTime.now(), task.getDueDate()).toDays();
                return daysLeft <= rule.getConditionValue() && daysLeft >= 0;
        }
        return false;
    }

    /* ------------------ ACTION EXECUTION ------------------ */
    private void executeAction(RuleDto rule, TaskDto task) {

        switch (rule.getActionType()) {

            case "SEND_REMINDER":
                sendReminder(task, rule);
                break;

            case "UPDATE_STATUS":
                updateTaskStatus(task, rule);
                break;
        }
    }

    /* ------------------ Send Email Notification ------------------ */
    private void sendReminder(TaskDto task, RuleDto rule) {

        NotificationRequestDto req = new NotificationRequestDto();
        req.setTo(task.getAssignee());
        req.setSubject("Task Reminder: " + task.getTitle());
        req.setMessage(rule.getActionPayload() != null
                ? rule.getActionPayload()
                : "Reminder: Please check your task.");
        req.setType("EMAIL");

        String url = notificationServiceUrl + "/api/notifications/send";
        restTemplate.postForEntity(url, req, String.class);
    }

    /* ------------------ Update Task Status ------------------ */
    private void updateTaskStatus(TaskDto task, RuleDto rule) {
        String url = taskServiceUrl + "/api/tasks/" + task.getId();

        Map<String, Object> body = new HashMap<>();
        body.put("title", task.getTitle());
        body.put("description", task.getDescription());
        body.put("status", rule.getActionPayload()); // new status
        body.put("assignee", task.getAssignee());
        body.put("dueDate", task.getDueDate());

        restTemplate.put(url, body);
    }

    /* ------------------ MANUAL RUN ------------------ */
    public AutomationRunResponse runOnce() {
        List<RuleDto> rules = getEnabledRules();
        rules.forEach(this::evaluateRule);

        return AutomationRunResponse.builder()
                .message("Rules executed manually")
                .rules(rules.size())
                .build();
    }
}
