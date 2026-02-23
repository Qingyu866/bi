package com.efficiency.controller;

import com.efficiency.common.response.Result;
import com.efficiency.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "数据分析")
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    @Operation(summary = "获取总览统计")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/weekly")
    @Operation(summary = "获取本周统计")
    public Result<Map<String, Object>> getWeeklyStatistics() {
        return Result.success(statisticsService.getWeeklyStatistics());
    }

    @GetMapping("/plan-type")
    @Operation(summary = "获取计划类型分布")
    public Result<Map<String, Object>> getPlanTypeDistribution() {
        return Result.success(statisticsService.getPlanTypeDistribution());
    }

    @GetMapping("/time-allocation")
    @Operation(summary = "获取时间分配统计")
    public Result<Map<String, Object>> getTimeAllocation() {
        return Result.success(statisticsService.getTimeAllocation());
    }
}
