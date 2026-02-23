package com.efficiency.service.tool.impl;

import com.efficiency.dto.request.TaskCreateRequest;
import com.efficiency.dto.response.TaskResponse;
import com.efficiency.service.TaskService;
import com.efficiency.service.tool.AbstractTool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CreateTaskTool extends AbstractTool {

    private final TaskService taskService;

    @Override
    public String getName() {
        return "create_task";
    }

    @Override
    public String getDescription() {
        return "在指定计划下创建一个新任务";
    }

    @Override
    public String getParameterDescription() {
        return "planId=计划ID (必需), subject=任务主题 (必需), content=任务内容 (可选), startTime=开始时间(yyyy-MM-dd HH:mm) (必需), endTime=结束时间(yyyy-MM-dd HH:mm) (必需), estimatedMinutes=预估时长(分钟) (可选), priority=优先级1-3 (可选，默认2)";
    }

    @Override
    protected void validateParams(Map<String, String> params) {
        getRequiredParam(params, "planId");
        getRequiredParam(params, "subject");
        getRequiredParam(params, "startTime");
        getRequiredParam(params, "endTime");
    }

    @Override
    protected String doExecute(Map<String, String> params) {
        try {
            TaskCreateRequest request = new TaskCreateRequest();
            request.setPlanId(getRequiredParam(params, "planId"));
            request.setSubject(getRequiredParam(params, "subject"));
            
            String content = getOptionalParam(params, "content", null);
            request.setContent(content != null ? content : "无内容");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            request.setStartTime(LocalDateTime.parse(getRequiredParam(params, "startTime"), formatter));
            request.setEndTime(LocalDateTime.parse(getRequiredParam(params, "endTime"), formatter));

            String estimatedMinutesStr = getOptionalParam(params, "estimatedMinutes", null);
            if (estimatedMinutesStr != null) {
                request.setEstimatedMinutes(Integer.parseInt(estimatedMinutesStr));
            }

            String priorityStr = getOptionalParam(params, "priority", null);
            if (priorityStr != null) {
                request.setPriority(Integer.parseInt(priorityStr));
            }

            TaskResponse task = taskService.createTask(request);
            return "任务创建成功！任务ID: " + task.getId() + ", 主题: " + task.getSubject();
        } catch (Exception e) {
            return "创建任务失败: " + e.getMessage();
        }
    }
}
