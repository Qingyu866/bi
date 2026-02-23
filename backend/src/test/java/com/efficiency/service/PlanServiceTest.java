package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.dto.request.PlanCreateRequest;
import com.efficiency.dto.response.PlanResponse;
import com.efficiency.entity.Plan;
import com.efficiency.mapper.PlanMapper;
import com.efficiency.mapper.TaskMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private PlanMapper planMapper;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private PlanService planService;

    private Plan testPlan;
    private PlanCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        testPlan = new Plan();
        testPlan.setId("1");
        testPlan.setUserId("1");
        testPlan.setDate(LocalDate.now());
        testPlan.setPlanType("STUDY");
        testPlan.setTotalHours(new BigDecimal("2.5"));
        testPlan.setStatus("ACTIVE");
        testPlan.setDescription("Test Description");

        createRequest = new PlanCreateRequest();
        createRequest.setDate(LocalDate.now());
        createRequest.setPlanType("STUDY");
        createRequest.setTotalHours(new BigDecimal("2.5"));
        createRequest.setDescription("Test Description");
        createRequest.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("创建计划成功")
    void createPlanSuccess() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdAsString).thenReturn("1");
            when(planMapper.insert(any(Plan.class))).thenAnswer(invocation -> {
                Plan plan = invocation.getArgument(0);
                plan.setId("1");
                return 1;
            });

            PlanResponse response = planService.createPlan(createRequest);

            assertNotNull(response);
            assertEquals("STUDY", response.getPlanType());
        }
    }

    @Test
    @DisplayName("获取计划详情成功")
    void getPlanByIdSuccess() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdAsString).thenReturn("1");
            when(planMapper.selectById("1")).thenReturn(testPlan);

            PlanResponse response = planService.getPlanById("1");

            assertNotNull(response);
            assertEquals("STUDY", response.getPlanType());
        }
    }

    @Test
    @DisplayName("删除计划成功")
    void deletePlanSuccess() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdAsString).thenReturn("1");
            when(planMapper.selectById("1")).thenReturn(testPlan);
            when(planMapper.deleteById("1")).thenReturn(1);

            assertDoesNotThrow(() -> planService.deletePlan("1"));
        }
    }
}
