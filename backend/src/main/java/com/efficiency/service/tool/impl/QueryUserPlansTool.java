package com.efficiency.service.tool.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.entity.Plan;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.service.tool.AbstractTool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class QueryUserPlansTool extends AbstractTool {

    private final PlanMapper planMapper;

    @Override
    public String getName() {
        return "query_user_plans";
    }

    @Override
    public String getDescription() {
        return "查询用户在指定日期的计划列表";
    }

    @Override
    public String getParameterDescription() {
        return "userId=用户ID (必需), date=日期(yyyy-MM-dd格式) (必需)";
    }

    @Override
    protected void validateParams(Map<String, String> params) {
        getRequiredParam(params, "userId");
        getRequiredParam(params, "date");
    }

    @Override
    protected String doExecute(Map<String, String> params) {
        String userId = getRequiredParam(params, "userId");
        String dateStr = getRequiredParam(params, "date");

        LocalDate date = LocalDate.parse(dateStr);

        LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Plan::getUserId, userId)
               .eq(Plan::getDate, date);
        List<Plan> plans = planMapper.selectList(wrapper);

        if (plans.isEmpty()) {
            return "该日期没有计划";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("找到 ").append(plans.size()).append(" 个计划：\n");
        for (Plan plan : plans) {
            sb.append("- ID: ").append(plan.getId())
          .append(", 类型: ").append(plan.getPlanType())
          .append(", 状态: ").append(plan.getStatus())
          .append("\n");
        }

        return sb.toString();
    }
}
