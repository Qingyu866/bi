package com.efficiency.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskResponse {

    private String id;
    private String planId;
    private String userId;
    private String subject;
    private String content;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer priority;
    private Integer estimatedMinutes;
    private Integer actualMinutes;
    private String status;
    private String completionNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
