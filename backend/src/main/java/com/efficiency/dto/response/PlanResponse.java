package com.efficiency.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PlanResponse {

    private String id;
    private String userId;
    private LocalDate date;
    private String title;
    private String planType;
    private String status;
    private BigDecimal totalHours;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TaskResponse> tasks;
}
