package com.efficiency.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AIGeneratePlanRequest {

    @NotBlank(message = "计划描述不能为空")
    private String description;
}
