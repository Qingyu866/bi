package com.efficiency.service.tool.impl;

import com.efficiency.service.tool.AbstractTool;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;

@Component
public class GetDateInfoTool extends AbstractTool {

    @Override
    public String getName() {
        return "get_date_info";
    }

    @Override
    public String getDescription() {
        return "获取当前日期信息，包括今天是星期几、本周的起止日期等";
    }

    @Override
    public String getParameterDescription() {
        return "无需参数";
    }

    @Override
    protected String doExecute(Map<String, String> params) {
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();

        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        StringBuilder sb = new StringBuilder();
        sb.append("当前日期信息：\n");
        sb.append("- 今天: ").append(today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"))).append("\n");
        sb.append("- 星期: ").append(getDayOfWeekChinese(dayOfWeek)).append("\n");
        sb.append("- 本周起止: ").append(weekStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
          .append(" 至 ").append(weekEnd.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).append("\n");
        sb.append("- 是周末: ").append(dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY ? "是" : "否").append("\n");

        return sb.toString();
    }

    private String getDayOfWeekChinese(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> "星期一";
            case TUESDAY -> "星期二";
            case WEDNESDAY -> "星期三";
            case THURSDAY -> "星期四";
            case FRIDAY -> "星期五";
            case SATURDAY -> "星期六";
            case SUNDAY -> "星期日";
        };
    }
}
