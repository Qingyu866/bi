package com.efficiency.controller;

import com.efficiency.common.response.Result;
import com.efficiency.entity.PlanTemplate;
import com.efficiency.service.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "模板中心")
@RestController
@RequestMapping("/template")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping("/public")
    @Operation(summary = "获取公开模板列表")
    public Result<List<PlanTemplate>> getPublicTemplates() {
        return Result.success(templateService.getPublicTemplates());
    }

    @GetMapping("/type/{taskType}")
    @Operation(summary = "获取指定类型的模板")
    public Result<List<PlanTemplate>> getTemplatesByType(@PathVariable String taskType) {
        return Result.success(templateService.getTemplatesByType(taskType));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取模板详情")
    public Result<PlanTemplate> getTemplateById(@PathVariable Long id) {
        return Result.success(templateService.getTemplateById(id));
    }

    @PostMapping
    @Operation(summary = "创建模板")
    public Result<PlanTemplate> createTemplate(@RequestBody PlanTemplate template) {
        return Result.success(templateService.createTemplate(template));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除模板")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return Result.success();
    }
}
