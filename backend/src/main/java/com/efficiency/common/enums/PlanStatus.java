package com.efficiency.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PlanStatus {

    ACTIVE("ACTIVE", "进行中"),
    ARCHIVED("ARCHIVED", "已归档"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String description;

    public static PlanStatus fromCode(String code) {
        for (PlanStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown plan status: " + code);
    }
}
