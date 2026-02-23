package com.efficiency.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.efficiency.common.response.Result;
import com.efficiency.dto.request.PageRequest;
import com.efficiency.dto.request.PlanCreateRequest;
import com.efficiency.dto.response.PlanResponse;
import com.efficiency.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "计划管理")
@RestController
@RequestMapping("/plan")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @PostMapping
    @Operation(summary = "创建计划")
    public Result<PlanResponse> createPlan(@Valid @RequestBody PlanCreateRequest request) {
        return Result.success(planService.createPlan(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取计划详情")
    public Result<PlanResponse> getPlanById(@PathVariable String id) {
        return Result.success(planService.getPlanById(id));
    }

    @GetMapping("/date/{date}")
    @Operation(summary = "获取指定日期的计划列表")
    public Result<Page<PlanResponse>> getPlansByDate(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            PageRequest pageRequest) {
        return Result.success(planService.getPlansByDate(date, pageRequest.getPageNum(), pageRequest.getPageSize()));
    }

    @GetMapping("/range")
    @Operation(summary = "获取日期范围内的计划列表")
    public Result<Page<PlanResponse>> getPlansByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            PageRequest pageRequest) {
        return Result.success(planService.getPlansByDateRange(startDate, endDate, pageRequest.getPageNum(), pageRequest.getPageSize()));
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有计划")
    public Result<java.util.List<PlanResponse>> getAllPlans() {
        return Result.success(planService.getAllPlans());
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新计划")
    public Result<PlanResponse> updatePlan(@PathVariable String id, @Valid @RequestBody PlanCreateRequest request) {
        return Result.success(planService.updatePlan(id, request));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新计划状态")
    public Result<Void> updatePlanStatus(@PathVariable String id, @RequestParam String status) {
        planService.updatePlanStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除计划")
    public Result<Void> deletePlan(@PathVariable String id) {
        planService.deletePlan(id);
        return Result.success();
    }
}
