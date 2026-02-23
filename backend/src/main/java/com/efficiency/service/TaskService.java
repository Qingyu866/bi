package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.common.exception.BusinessException;
import com.efficiency.dto.request.TaskCreateRequest;
import com.efficiency.dto.response.TaskResponse;
import com.efficiency.entity.Plan;
import com.efficiency.entity.Task;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final PlanMapper planMapper;
    private final PermissionService permissionService;

    @Transactional
    public TaskResponse createTask(TaskCreateRequest request) {
        String userId = StpUtil.getLoginIdAsString();

        Plan plan = planMapper.selectById(request.getPlanId());
        if (plan == null) {
            throw new BusinessException("计划不存在");
        }
        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("无权在该计划下创建任务");
        }

        if (request.getStartTime() != null && request.getEndTime() != null) {
            if (request.getEndTime().isBefore(request.getStartTime())) {
                throw new BusinessException("结束时间不能早于开始时间");
            }
            if (taskMapper.hasOverlappingTasks(userId, request.getStartTime(), request.getEndTime(), "")) {
                throw new BusinessException("该时间段与已有任务存在冲突");
            }
        }

        Task task = new Task();
        task.setPlanId(request.getPlanId());
        task.setUserId(userId);
        task.setSubject(request.getSubject());
        task.setContent(request.getContent());
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getEndTime());
        task.setPriority(request.getPriority());
        task.setEstimatedMinutes(request.getEstimatedMinutes());
        task.setStatus("PENDING");

        taskMapper.insert(task);

        return buildTaskResponse(task);
    }

    public TaskResponse getTaskById(String id) {
        Task task = permissionService.getTaskWithPermission(id);
        return buildTaskResponse(task);
    }

    public List<TaskResponse> getTasksByPlanId(String planId) {
        permissionService.checkPlanOwner(planId);

        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getPlanId, planId)
               .orderByAsc(Task::getStartTime);

        return taskMapper.selectList(wrapper).stream()
                .map(this::buildTaskResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskResponse updateTask(String id, TaskCreateRequest request) {
        Task task = permissionService.getTaskWithPermission(id, "修改");

        if (request.getStartTime() != null && request.getEndTime() != null) {
            if (request.getEndTime().isBefore(request.getStartTime())) {
                throw new BusinessException("结束时间不能早于开始时间");
            }
            if (taskMapper.hasOverlappingTasks(task.getUserId(), request.getStartTime(), request.getEndTime(), id)) {
                throw new BusinessException("该时间段与已有任务存在冲突");
            }
        }

        task.setSubject(request.getSubject());
        task.setContent(request.getContent());
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getEndTime());
        task.setPriority(request.getPriority());
        task.setEstimatedMinutes(request.getEstimatedMinutes());

        taskMapper.updateById(task);

        return buildTaskResponse(task);
    }

    @Transactional
    public void updateTaskStatus(String id, String status) {
        Task task = permissionService.getTaskWithPermission(id, "修改");

        task.setStatus(status);
        taskMapper.updateById(task);
    }

    @Transactional
    public void updateTaskActualMinutes(String id, Integer actualMinutes) {
        Task task = permissionService.getTaskWithPermission(id, "修改");

        task.setActualMinutes(actualMinutes);
        taskMapper.updateById(task);
    }

    @Transactional
    public void deleteTask(String id) {
        permissionService.getTaskWithPermission(id, "删除");
        taskMapper.deleteById(id);
    }

    private TaskResponse buildTaskResponse(Task task) {
        TaskResponse response = new TaskResponse();
        BeanUtils.copyProperties(task, response);
        return response;
    }
}
