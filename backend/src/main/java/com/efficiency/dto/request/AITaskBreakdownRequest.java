package com.efficiency.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AITaskBreakdownRequest {

    @NotBlank(message = "任务描述不能为空")
    private String taskDescription;

    private String planId;
}
