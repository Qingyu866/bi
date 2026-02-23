package com.efficiency.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskCreateRequest {

    @NotBlank(message = "计划ID不能为空")
    private String planId;

    @NotBlank(message = "任务主题不能为空")
    private String subject;

    private String content;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private Integer priority = 2;

    private Integer estimatedMinutes;
}
