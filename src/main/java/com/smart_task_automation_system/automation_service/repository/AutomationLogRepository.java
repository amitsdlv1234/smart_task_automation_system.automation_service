package com.smart_task_automation_system.automation_service.repository;

import com.smart_task_automation_system.automation_service.entity.AutomationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface AutomationLogRepository extends JpaRepository<AutomationLog,Long> {


    Optional<AutomationLog> findByTaskIdAndRuleIdAndExecutionDate(
            Long taskId,
            Long ruleId,
            String executionDate
    );
}
