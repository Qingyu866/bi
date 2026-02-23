package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.entity.Plan;
import com.efficiency.entity.Task;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final PlanMapper planMapper;
    private final TaskMapper taskMapper;

    public Map<String, Object> getOverview() {
        String userId = StpUtil.getLoginIdAsString();
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<Plan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(Plan::getUserId, userId);
        Long totalPlans = planMapper.selectCount(planWrapper);
        result.put("totalPlans", totalPlans);

        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getUserId, userId);
        Long totalTasks = taskMapper.selectCount(taskWrapper);
        result.put("totalTasks", totalTasks);

        LambdaQueryWrapper<Task> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(Task::getUserId, userId)
                        .eq(Task::getStatus, "COMPLETED");
        Long completedTasks = taskMapper.selectCount(completedWrapper);
        result.put("completedTasks", completedTasks);

        if (totalTasks > 0) {
            BigDecimal completionRate = new BigDecimal(completedTasks)
                    .divide(new BigDecimal(totalTasks), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            result.put("completionRate", completionRate);
        } else {
            result.put("completionRate", BigDecimal.ZERO);
        }

        return result;
    }

    public Map<String, Object> getWeeklyStatistics() {
        String userId = StpUtil.getLoginIdAsString();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate weekEnd = weekStart.plusDays(6);

        Map<String, Object> result = new HashMap<>();
        result.put("weekStart", weekStart);
        result.put("weekEnd", weekEnd);

        LambdaQueryWrapper<Plan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(Plan::getUserId, userId)
                   .between(Plan::getDate, weekStart, weekEnd);
        Long weekPlans = planMapper.selectCount(planWrapper);
        result.put("weekPlans", weekPlans);

        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getUserId, userId)
                   .ge(Task::getStartTime, weekStart.atStartOfDay())
                   .le(Task::getEndTime, weekEnd.plusDays(1).atStartOfDay());
        Long weekTasks = taskMapper.selectCount(taskWrapper);
        result.put("weekTasks", weekTasks);

        LambdaQueryWrapper<Task> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(Task::getUserId, userId)
                        .eq(Task::getStatus, "COMPLETED")
                        .ge(Task::getStartTime, weekStart.atStartOfDay())
                        .le(Task::getEndTime, weekEnd.plusDays(1).atStartOfDay());
        Long weekCompleted = taskMapper.selectCount(completedWrapper);
        result.put("weekCompleted", weekCompleted);

        return result;
    }

    public Map<String, Object> getPlanTypeDistribution() {
        String userId = StpUtil.getLoginIdAsString();
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> counts = planMapper.countByPlanType(userId);
        Map<String, Long> distribution = new HashMap<>();
        
        for (Map<String, Object> row : counts) {
            String planType = (String) row.get("planType");
            Long count = ((Number) row.get("count")).longValue();
            distribution.put(planType, count);
        }

        result.put("distribution", distribution);
        return result;
    }

    public Map<String, Object> getTimeAllocation() {
        String userId = StpUtil.getLoginIdAsString();
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<Task> estimatedWrapper = new LambdaQueryWrapper<>();
        estimatedWrapper.eq(Task::getUserId, userId)
                        .isNotNull(Task::getEstimatedMinutes);
        List<Task> tasks = taskMapper.selectList(estimatedWrapper);

        int totalEstimated = tasks.stream()
                .mapToInt(t -> t.getEstimatedMinutes() != null ? t.getEstimatedMinutes() : 0)
                .sum();

        int totalActual = tasks.stream()
                .mapToInt(t -> t.getActualMinutes() != null ? t.getActualMinutes() : 0)
                .sum();

        result.put("totalEstimatedMinutes", totalEstimated);
        result.put("totalActualMinutes", totalActual);
        result.put("totalEstimatedHours", new BigDecimal(totalEstimated).divide(new BigDecimal(60), 2, RoundingMode.HALF_UP));
        result.put("totalActualHours", new BigDecimal(totalActual).divide(new BigDecimal(60), 2, RoundingMode.HALF_UP));

        if (totalEstimated > 0) {
            BigDecimal efficiency = new BigDecimal(totalActual)
                    .divide(new BigDecimal(totalEstimated), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            result.put("timeEfficiency", efficiency);
        } else {
            result.put("timeEfficiency", BigDecimal.ZERO);
        }

        return result;
    }
}
