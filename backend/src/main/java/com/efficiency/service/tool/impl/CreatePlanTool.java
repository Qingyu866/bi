package com.efficiency.service.tool.impl;

import com.efficiency.dto.request.PlanCreateRequest;
import com.efficiency.service.PlanService;
import com.efficiency.service.tool.AbstractTool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CreatePlanTool extends AbstractTool {

    private final PlanService planService;

    @Override
    public String getName() {
        return "create_plan";
    }

    @Override
    public String getDescription() {
        return "为用户创建一个新的学习或工作计划";
    }

    @Override
    public String getParameterDescription() {
        return "planType=计划类型 (必需), date=计划日期(yyyy-MM-dd) (必需), title=标题 (可选), description=描述 (可选), totalHours=总时长 (可选), status=状态 (可选，默认ACTIVE)";
    }

    @Override
    protected void validateParams(Map<String, String> params) {
        getRequiredParam(params, "planType");
        getRequiredParam(params, "date");
    }

    @Override
    protected String doExecute(Map<String, String> params) {
        try {
            PlanCreateRequest request = new PlanCreateRequest();
            request.setPlanType(getRequiredParam(params, "planType"));
            request.setDate(LocalDate.parse(getRequiredParam(params, "date")));
            request.setTitle(getOptionalParam(params, "title", null));
            request.setDescription(getOptionalParam(params, "description", null));
            
            String totalHoursStr = getOptionalParam(params, "totalHours", null);
            if (totalHoursStr != null) {
                request.setTotalHours(new BigDecimal(totalHoursStr));
            }

            String statusStr = getOptionalParam(params, "status", null);
            if (statusStr != null) {
                request.setStatus(statusStr);
            }

            var plan = planService.createPlan(request);

            return "计划创建成功！计划ID: " + plan.getId() + ", 类型: " + plan.getPlanType() + ", 标题: " + plan.getTitle() + ", 日期: " + plan.getDate();
        } catch (Exception e) {
            return "创建计划失败: " + e.getMessage();
        }
    }
}
