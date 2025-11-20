package com.smart_task_automation_system.automation_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "automation_logs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"taskId", "ruleId", "executionDate"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long taskId;
    private Long ruleId;

    private String action;
    private String status;

    @Column(length = 2000)
    private String message;

    private LocalDateTime executedAt;

    // Used for unique constraint (YYYY-MM-DD)
    private String executionDate;

    @PrePersist
    public void prePersist() {
        executedAt = LocalDateTime.now();
        executionDate = executedAt.toLocalDate().toString();
    }
}
