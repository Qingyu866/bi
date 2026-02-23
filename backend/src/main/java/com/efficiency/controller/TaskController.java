package com.efficiency.controller;

import com.efficiency.common.response.Result;
import com.efficiency.dto.request.TaskCreateRequest;
import com.efficiency.dto.response.TaskResponse;
import com.efficiency.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "任务管理")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "创建任务")
    public Result<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        return Result.success(taskService.createTask(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取任务详情")
    public Result<TaskResponse> getTaskById(@PathVariable String id) {
        return Result.success(taskService.getTaskById(id));
    }

    @GetMapping("/plan/{planId}")
    @Operation(summary = "获取计划下的所有任务")
    public Result<List<TaskResponse>> getTasksByPlanId(@PathVariable String planId) {
        return Result.success(taskService.getTasksByPlanId(planId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新任务")
    public Result<TaskResponse> updateTask(@PathVariable String id, @Valid @RequestBody TaskCreateRequest request) {
        return Result.success(taskService.updateTask(id, request));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新任务状态")
    public Result<Void> updateTaskStatus(@PathVariable String id, @RequestParam String status) {
        taskService.updateTaskStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/actual")
    @Operation(summary = "更新任务实际时长")
    public Result<Void> updateTaskActualMinutes(@PathVariable String id, @RequestParam Integer actualMinutes) {
        taskService.updateTaskActualMinutes(id, actualMinutes);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务")
    public Result<Void> deleteTask(@PathVariable String id) {
        taskService.deleteTask(id);
        return Result.success();
    }
}
