package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.efficiency.common.exception.BusinessException;
import com.efficiency.dto.request.PlanCreateRequest;
import com.efficiency.dto.response.PlanResponse;
import com.efficiency.dto.response.TaskResponse;
import com.efficiency.entity.Plan;
import com.efficiency.entity.Task;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanMapper planMapper;
    private final TaskMapper taskMapper;
    private final PermissionService permissionService;

    @Transactional
    public PlanResponse createPlan(PlanCreateRequest request) {
        String userId = StpUtil.getLoginIdAsString();

        Plan plan = new Plan();
        plan.setUserId(userId);
        plan.setDate(request.getDate());
        plan.setTitle(request.getTitle());
        plan.setPlanType(request.getPlanType());
        plan.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");
        plan.setTotalHours(request.getTotalHours());
        plan.setDescription(request.getDescription());

        planMapper.insert(plan);

        return buildPlanResponse(plan);
    }

    public PlanResponse getPlanById(String id) {
        Plan plan = permissionService.getPlanWithPermission(id);

        PlanResponse response = buildPlanResponse(plan);
        response.setTasks(getTasksByPlanId(id));
        return response;
    }

    public Page<PlanResponse> getPlansByDate(LocalDate date, int pageNum, int pageSize) {
        String userId = StpUtil.getLoginIdAsString();

        LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Plan::getUserId, userId)
               .eq(Plan::getDate, date)
               .orderByDesc(Plan::getCreatedAt);

        Page<Plan> page = planMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        Page<PlanResponse> responsePage = new Page<>();
        responsePage.setCurrent(page.getCurrent());
        responsePage.setSize(page.getSize());
        responsePage.setTotal(page.getTotal());
        responsePage.setRecords(page.getRecords().stream()
                .map(this::buildPlanResponse)
                .collect(Collectors.toList()));

        return responsePage;
    }

    public Page<PlanResponse> getPlansByDateRange(LocalDate startDate, LocalDate endDate, int pageNum, int pageSize) {
        String userId = StpUtil.getLoginIdAsString();

        LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Plan::getUserId, userId)
               .between(Plan::getDate, startDate, endDate)
               .orderByDesc(Plan::getDate);

        Page<Plan> page = planMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        Page<PlanResponse> responsePage = new Page<>();
        responsePage.setCurrent(page.getCurrent());
        responsePage.setSize(page.getSize());
        responsePage.setTotal(page.getTotal());
        responsePage.setRecords(page.getRecords().stream()
                .map(this::buildPlanResponse)
                .collect(Collectors.toList()));

        return responsePage;
    }

    public List<PlanResponse> getAllPlans() {
        String userId = StpUtil.getLoginIdAsString();

        LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Plan::getUserId, userId)
               .orderByDesc(Plan::getDate);

        return planMapper.selectList(wrapper).stream()
                .map(this::buildPlanResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PlanResponse updatePlan(String id, PlanCreateRequest request) {
        Plan plan = permissionService.getPlanWithPermission(id, "修改");

        plan.setDate(request.getDate());
        plan.setTitle(request.getTitle());
        plan.setPlanType(request.getPlanType());
        plan.setStatus(request.getStatus());
        plan.setTotalHours(request.getTotalHours());
        plan.setDescription(request.getDescription());

        planMapper.updateById(plan);

        return buildPlanResponse(plan);
    }

    @Transactional
    public void updatePlanStatus(String id, String status) {
        Plan plan = permissionService.getPlanWithPermission(id, "修改");

        plan.setStatus(status);
        planMapper.updateById(plan);
    }

    @Transactional
    public void deletePlan(String id) {
        permissionService.getPlanWithPermission(id, "删除");

        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getPlanId, id);
        taskMapper.delete(taskWrapper);

        planMapper.deleteById(id);
    }

    private List<TaskResponse> getTasksByPlanId(String planId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getPlanId, planId)
               .orderByAsc(Task::getStartTime);

        return taskMapper.selectList(wrapper).stream()
                .map(this::buildTaskResponse)
                .collect(Collectors.toList());
    }

    private PlanResponse buildPlanResponse(Plan plan) {
        PlanResponse response = new PlanResponse();
        BeanUtils.copyProperties(plan, response);
        return response;
    }

    private TaskResponse buildTaskResponse(Task task) {
        TaskResponse response = new TaskResponse();
        BeanUtils.copyProperties(task, response);
        return response;
    }
}
