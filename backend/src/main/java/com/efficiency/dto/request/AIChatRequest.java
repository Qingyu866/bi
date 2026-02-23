package com.efficiency.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AIChatRequest {

    @NotBlank(message = "问题不能为空")
    private String query;
}
