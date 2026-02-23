package com.efficiency.service.langchain;

import com.efficiency.dto.request.TaskCreateRequest;
import com.efficiency.dto.response.TaskResponse;
import com.efficiency.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskTools {

    private final TaskService taskService;

    @dev.langchain4j.agent.tool.Tool("在指定计划下创建一个新任务")
    public String createTask(
            String planId,
            String subject,
            String content,
            String startTime,
            String endTime,
            Integer estimatedMinutes,
            Integer priority
    ) {
        log.info("🔧 [Tool] createTask called: planId={}, subject={}", planId, subject);
        try {
            TaskCreateRequest request = new TaskCreateRequest();
            request.setPlanId(planId);
            request.setSubject(subject);
            request.setContent(content != null ? content : "无内容");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            request.setStartTime(LocalDateTime.parse(startTime, formatter));
            request.setEndTime(LocalDateTime.parse(endTime, formatter));
            request.setEstimatedMinutes(estimatedMinutes);
            request.setPriority(priority != null ? priority : 2);

            TaskResponse task = taskService.createTask(request);
            String result = "任务创建成功！任务ID: " + task.getId() + ", 主题: " + task.getSubject();
            log.info("✅ [Tool] createTask result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("❌ [Tool] createTask error: {}", e.getMessage(), e);
            return "创建任务失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("查询计划下的所有任务")
    public String queryTasks(String planId) {
        log.info("🔧 [Tool] queryTasks called: planId={}", planId);
        try {
            var tasks = taskService.getTasksByPlanId(planId);
            if (tasks.isEmpty()) {
                return "该计划下没有任务";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("找到 ").append(tasks.size()).append(" 个任务：\n");
            for (TaskResponse task : tasks) {
                sb.append("- ID: ").append(task.getId())
                  .append(", 主题: ").append(task.getSubject())
                  .append(", 时间: ").append(task.getStartTime())
                  .append(" - ").append(task.getEndTime())
                  .append(", 状态: ").append(task.getStatus())
                  .append("\n");
            }
            log.info("✅ [Tool] queryTasks result: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("❌ [Tool] queryTasks error: {}", e.getMessage(), e);
            return "查询任务失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("删除指定的任务")
    public String deleteTask(String taskId) {
        log.info("🔧 [Tool] deleteTask called: taskId={}", taskId);
        try {
            taskService.deleteTask(taskId);
            String result = "任务删除成功！任务ID: " + taskId;
            log.info("✅ [Tool] deleteTask result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("❌ [Tool] deleteTask error: {}", e.getMessage(), e);
            return "删除任务失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("更新任务状态（PENDING/IN_PROGRESS/COMPLETED/CANCELLED）")
    public String updateTaskStatus(String taskId, String status) {
        log.info("🔧 [Tool] updateTaskStatus called: taskId={}, status={}", taskId, status);
        try {
            taskService.updateTaskStatus(taskId, status);
            String result = "任务状态更新成功！任务ID: " + taskId + ", 新状态: " + status;
            log.info("✅ [Tool] updateTaskStatus result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("❌ [Tool] updateTaskStatus error: {}", e.getMessage(), e);
            return "更新任务状态失败: " + e.getMessage();
        }
    }
}
