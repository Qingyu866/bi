package com.efficiency.service.langchain;

import com.efficiency.dto.request.PlanCreateRequest;
import com.efficiency.dto.response.PlanResponse;
import com.efficiency.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PlanTools {

    private final PlanService planService;

    @dev.langchain4j.agent.tool.Tool("创建一个新的学习或工作计划")
    public String createPlan(
            String planType,
            String date,
            String title,
            String description,
            Double totalHours,
            String status
    ) {
        log.info("🔧 [Tool] createPlan called: planType={}, date={}, title={}", planType, date, title);
        try {
            PlanCreateRequest request = new PlanCreateRequest();
            request.setPlanType(planType);
            request.setTitle(title);
            request.setDate(LocalDate.parse(date));
            request.setDescription(description);
            if (totalHours != null) {
                request.setTotalHours(BigDecimal.valueOf(totalHours));
            }
            if (status != null) {
                request.setStatus(status);
            }

            PlanResponse plan = planService.createPlan(request);
            String result = "计划创建成功！计划ID: " + plan.getId() + ", 类型: " + plan.getPlanType() + ", 标题: " + plan.getTitle() + ", 日期: " + plan.getDate();
            log.info("✅ [Tool] createPlan result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("❌ [Tool] createPlan error: {}", e.getMessage(), e);
            return "创建计划失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("查询用户在指定日期的计划列表")
    public String queryPlansByDate(String date) {
        log.info("🔧 [Tool] queryPlansByDate called: date={}", date);
        try {
            var plans = planService.getPlansByDate(LocalDate.parse(date), 1, 100);
            if (plans.getRecords().isEmpty()) {
                return "该日期没有计划";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("找到 ").append(plans.getRecords().size()).append(" 个计划：\n");
            for (PlanResponse plan : plans.getRecords()) {
                sb.append("- ID: ").append(plan.getId())
                  .append(", 标题: ").append(plan.getTitle())
                  .append(", 类型: ").append(plan.getPlanType())
                  .append(", 状态: ").append(plan.getStatus())
                  .append("\n");
            }
            log.info("✅ [Tool] queryPlansByDate result: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("❌ [Tool] queryPlansByDate error: {}", e.getMessage(), e);
            return "查询计划失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("查询用户在日期范围内的所有计划，例如查询本周的计划")
    public String queryPlansByDateRange(String startDate, String endDate) {
        log.info("🔧 [Tool] queryPlansByDateRange called: startDate={}, endDate={}", startDate, endDate);
        try {
            var plans = planService.getPlansByDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate), 1, 100);
            if (plans.getRecords().isEmpty()) {
                return "该日期范围内没有计划";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("在 ").append(startDate).append(" 至 ").append(endDate).append(" 期间找到 ")
              .append(plans.getRecords().size()).append(" 个计划：\n");
            for (PlanResponse plan : plans.getRecords()) {
                sb.append("- 日期: ").append(plan.getDate())
                  .append(", ID: ").append(plan.getId())
                  .append(", 标题: ").append(plan.getTitle())
                  .append(", 类型: ").append(plan.getPlanType())
                  .append(", 状态: ").append(plan.getStatus())
                  .append("\n");
            }
            log.info("✅ [Tool] queryPlansByDateRange result: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("❌ [Tool] queryPlansByDateRange error: {}", e.getMessage(), e);
            return "查询计划失败: " + e.getMessage();
        }
    }

    @dev.langchain4j.agent.tool.Tool("查询用户的所有计划")
    public String queryAllPlans() {
        log.info("🔧 [Tool] queryAllPlans called");
        try {
            var plans = planService.getAllPlans();
            if (plans.isEmpty()) {
                return "目前没有任何计划";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("找到 ").append(plans.size()).append(" 个计划：\n");
            for (PlanResponse plan : plans) {
                sb.append("- 日期: ").append(plan.getDate())
                  .append(", ID: ").append(plan.getId())
                  .append(", 标题: ").append(plan.getTitle())
                  .append(", 类型: ").append(plan.getPlanType())
                  .append(", 状态: ").append(plan.getStatus())
                  .append("\n");
            }
            log.info("✅ [Tool] queryAllPlans result: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("❌ [Tool] queryAllPlans error: {}", e.getMessage(), e);
            return "查询计划失败: " + e.getMessage();
        }
    }
}
