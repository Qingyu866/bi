package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.efficiency.common.exception.BusinessException;
import com.efficiency.entity.Plan;
import com.efficiency.entity.Task;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PlanMapper planMapper;
    private final TaskMapper taskMapper;

    public String getCurrentUserId() {
        return StpUtil.getLoginIdAsString();
    }

    public Plan getPlanWithPermission(String planId) {
        return getPlanWithPermission(planId, "访问");
    }

    public Plan getPlanWithPermission(String planId, String action) {
        String userId = getCurrentUserId();
        Plan plan = planMapper.selectById(planId);
        
        if (plan == null) {
            throw new BusinessException("计划不存在");
        }
        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("无权" + action + "该计划");
        }
        
        return plan;
    }

    public Task getTaskWithPermission(String taskId) {
        return getTaskWithPermission(taskId, "访问");
    }

    public Task getTaskWithPermission(String taskId, String action) {
        String userId = getCurrentUserId();
        Task task = taskMapper.selectById(taskId);
        
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getUserId().equals(userId)) {
            throw new BusinessException("无权" + action + "该任务");
        }
        
        return task;
    }

    public void checkPlanOwner(String planId) {
        getPlanWithPermission(planId);
    }

    public void checkTaskOwner(String taskId) {
        getTaskWithPermission(taskId);
    }
}
