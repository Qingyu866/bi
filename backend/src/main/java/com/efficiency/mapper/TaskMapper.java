package com.efficiency.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.efficiency.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    @Select("""
        SELECT COUNT(*) FROM task 
        WHERE user_id = #{userId} 
        AND id != #{excludeTaskId}
        AND (
            (start_time <= #{startTime} AND end_time > #{startTime})
            OR (start_time < #{endTime} AND end_time >= #{endTime})
            OR (start_time >= #{startTime} AND end_time <= #{endTime})
        )
        """)
    int countOverlappingTasks(
            @Param("userId") String userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeTaskId") String excludeTaskId
    );

    default boolean hasOverlappingTasks(String userId, LocalDateTime startTime, LocalDateTime endTime, String excludeTaskId) {
        return countOverlappingTasks(userId, startTime, endTime, excludeTaskId) > 0;
    }
}
