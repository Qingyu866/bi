package com.efficiency.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.efficiency.entity.Plan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlanMapper extends BaseMapper<Plan> {

    @Select("SELECT plan_type as planType, COUNT(*) as count FROM plan WHERE user_id = #{userId} GROUP BY plan_type")
    List<Map<String, Object>> countByPlanType(@Param("userId") String userId);
}
