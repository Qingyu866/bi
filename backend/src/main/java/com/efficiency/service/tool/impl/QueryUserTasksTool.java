package com.efficiency.service.tool.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.entity.Task;
import com.efficiency.mapper.TaskMapper;
import com.efficiency.service.tool.AbstractTool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class QueryUserTasksTool extends AbstractTool {

    private final TaskMapper taskMapper;

    @Override
    public String getName() {
        return "query_user_tasks";
    }

    @Override
    public String getDescription() {
        return "查询用户的所有任务或指定计划下的任务";
    }

    @Override
    public String getParameterDescription() {
        return "userId=用户ID (必需), planId=计划ID (可选，不传则查询所有任务), status=任务状态 (可选)";
    }

    @Override
    protected void validateParams(Map<String, String> params) {
        getRequiredParam(params, "userId");
    }

    @Override
    protected String doExecute(Map<String, String> params) {
        String userId = getRequiredParam(params, "userId");
        String planId = getOptionalParam(params, "planId", null);
        String status = getOptionalParam(params, "status", null);

        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getUserId, userId);

        if (planId != null) {
            wrapper.eq(Task::getPlanId, planId);
        }

        if (status != null) {
            wrapper.eq(Task::getStatus, status);
        }

        wrapper.orderByAsc(Task::getStartTime);

        List<Task> tasks = taskMapper.selectList(wrapper);

        if (tasks.isEmpty()) {
            return "没有找到符合条件的任务";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("找到 ").append(tasks.size()).append(" 个任务：\n");
        for (Task task : tasks) {
            sb.append("- ID: ").append(task.getId())
              .append(", 主题: ").append(task.getSubject())
              .append(", 状态: ").append(task.getStatus())
              .append(", 优先级: ").append(task.getPriority())
              .append(", 预估时长: ").append(task.getEstimatedMinutes()).append("分钟")
              .append(", 实际时长: ").append(task.getActualMinutes() != null ? task.getActualMinutes() + "分钟" : "未记录")
              .append("\n");
        }
        return sb.toString();
    }
}
