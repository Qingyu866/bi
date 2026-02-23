package com.efficiency.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    @TableField("plan_id")
    private String planId;

    @TableField("user_id")
    private String userId;

    @TableField("subject")
    private String subject;

    @TableField("content")
    private String content;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("priority")
    private Integer priority;

    @TableField("status")
    private String status;

    @TableField("estimated_minutes")
    private Integer estimatedMinutes;

    @TableField("actual_minutes")
    private Integer actualMinutes;

    @TableField("completion_note")
    private String completionNote;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
