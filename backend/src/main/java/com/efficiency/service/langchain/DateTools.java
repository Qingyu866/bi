package com.efficiency.service.langchain;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

@Slf4j
@Component
public class DateTools {

    private static final String[] WEEK_DAYS = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
    private static final DateTimeFormatter DATE_FORMATTER_CN = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static String getWeekDayChinese(DayOfWeek dayOfWeek) {
        return WEEK_DAYS[dayOfWeek.getValue() - 1];
    }

    @dev.langchain4j.agent.tool.Tool("获取当前日期信息，包括今天日期、星期、本周起止日期等")
    public String getCurrentDateInfo() {
        log.info("🔧 [Tool] getCurrentDateInfo called");
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();
        
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        StringBuilder sb = new StringBuilder();
        sb.append("当前日期信息：\n");
        sb.append("- 今天: ").append(today.format(DATE_FORMATTER_CN)).append("\n");
        sb.append("- 日期: ").append(today.format(DATE_FORMATTER)).append("\n");
        sb.append("- 星期: ").append(getWeekDayChinese(dayOfWeek)).append("\n");
        sb.append("- 本周起止: ").append(weekStart.format(DATE_FORMATTER))
          .append(" 至 ").append(weekEnd.format(DATE_FORMATTER)).append("\n");
        sb.append("- 是周末: ").append(dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY ? "是" : "否").append("\n");

        String result = sb.toString();
        log.info("✅ [Tool] getCurrentDateInfo result: {}", result.replace("\n", " "));
        return result;
    }

    @dev.langchain4j.agent.tool.Tool("获取指定日期是星期几")
    public String getDayOfWeek(String date) {
        log.info("🔧 [Tool] getDayOfWeek called: date={}", date);
        try {
            LocalDate localDate = LocalDate.parse(date);
            DayOfWeek dayOfWeek = localDate.getDayOfWeek();
            String result = date + " 是 " + getWeekDayChinese(dayOfWeek);
            log.info("✅ [Tool] getDayOfWeek result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("❌ [Tool] getDayOfWeek error: {}", e.getMessage());
            return "日期解析失败: " + e.getMessage();
        }
    }
}
