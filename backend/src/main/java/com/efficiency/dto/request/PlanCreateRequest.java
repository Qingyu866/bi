package com.efficiency.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PlanCreateRequest {

    @NotNull(message = "日期不能为空")
    private LocalDate date;

    private String title;

    @NotBlank(message = "计划类型不能为空")
    private String planType;

    private String status = "ACTIVE";

    private BigDecimal totalHours;

    private String description;
}
