package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.efficiency.service.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReActAgentService {

    private final DeepSeekClient deepSeekClient;
    private final List<Tool> tools;

    private static final int MAX_ITERATIONS = 10;
    private static final Pattern ACTION_PATTERN = Pattern.compile("Action:\\s*(\\w+)\\s*\\[([^\\]]*)\\]", Pattern.CASE_INSENSITIVE);
    private static final Pattern THOUGHT_PATTERN = Pattern.compile("Thought:\\s*(.+?)(?=Action:|Answer:|$)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern ANSWER_PATTERN = Pattern.compile("Answer:\\s*(.+)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public String process(String userQuery) {
        String userId = StpUtil.getLoginIdAsString();
        return process(userQuery, userId);
    }

    public String process(String userQuery, String userId) {
        log.info("\n" + "=".repeat(80));
        log.info("🚀 [ReAct Agent] 开始处理用户请求");
        log.info("📝 用户ID: {}", userId);
        log.info("📝 用户问题: {}", userQuery);
        log.info("=".repeat(80));

        String toolDescriptions = buildToolDescriptions();
        String systemPrompt = buildSystemPrompt(toolDescriptions);
        String prompt = buildUserPrompt(userQuery, userId);

        log.info("\n📋 [System Prompt] 系统提示已构建 (包含日期和工具信息)");
        log.info("📋 [User Prompt] {}", prompt.replace("\n", " ").trim());

        log.info("\n" + "-".repeat(80));
        log.info("🤖 [LLM] 正在调用 DeepSeek API...");
        String response = deepSeekClient.chat(systemPrompt, prompt);
        log.info("🤖 [LLM Response] 收到响应:\n{}", response);
        log.info("-".repeat(80));

        return processReActLoop(systemPrompt, response, userId, 0);
    }

    private String processReActLoop(String systemPrompt, String currentResponse, String userId, int iteration) {
        log.info("\n" + "=".repeat(80));
        log.info("🔄 [ReAct Loop] 第 {} 次迭代", iteration + 1);
        log.info("=".repeat(80));

        if (iteration >= MAX_ITERATIONS) {
            log.warn("⚠️ [ReAct] 达到最大迭代次数 {}，终止执行", MAX_ITERATIONS);
            return "抱歉，我无法在有限的步骤内完成这个任务。请尝试简化您的问题。";
        }

        // 提取并显示 Thought
        Matcher thoughtMatcher = THOUGHT_PATTERN.matcher(currentResponse);
        if (thoughtMatcher.find()) {
            String thought = thoughtMatcher.group(1).trim();
            log.info("💭 [Thought] AI推理过程:\n    {}", thought.replace("\n", "\n    "));
        }

        if (containsAnswer(currentResponse)) {
            String answer = extractAnswer(currentResponse);
            log.info("\n" + "🎉 ".repeat(20));
            log.info("✅ [Final Answer] 最终答案:\n    {}", answer.replace("\n", "\n    "));
            log.info("🎉 ".repeat(20));
            return answer;
        }

        Optional<Action> actionOpt = parseAction(currentResponse);
        if (actionOpt.isEmpty()) {
            log.warn("⚠️ [ReAct] 无法解析 Action，直接返回响应");
            return currentResponse;
        }

        Action action = actionOpt.get();
        log.info("🎯 [Action] 执行工具: {} ", action.toolName);
        log.info("📌 [Action Params] 参数: {}", action.params);

        Tool tool = findTool(action.toolName);
        if (tool == null) {
            String observation = "Observation: 工具 " + action.toolName + " 不存在。可用工具: " + getAvailableToolNames();
            log.error("❌ [Observation] 工具不存在: {}", action.toolName);
            log.info("📋 [Observation] 可用工具: {}", getAvailableToolNames());

            String newPrompt = currentResponse + "\n" + observation + "\n\n请重新思考并选择正确的工具。";
            log.info("🤖 [LLM] 正在重新调用 DeepSeek API...");
            String newResponse = deepSeekClient.chat(systemPrompt, newPrompt);
            log.info("🤖 [LLM Response] 收到响应:\n{}", newResponse);
            return processReActLoop(systemPrompt, newResponse, userId, iteration + 1);
        }

        Map<String, String> params = parseActionParams(action.params);
        if (params.containsKey("userId") == false && requiresUserId(tool)) {
            params.put("userId", userId);
            log.info("📌 [Auto Fill] 自动填充 userId: {}", userId);
        }

        log.info("🔧 [Tool Execute] 正在执行工具: {} ...", tool.getName());
        String toolResult = tool.execute(params);
        String observation = "Observation: " + toolResult;

        log.info("👀 [Observation] 工具执行结果:\n    {}", toolResult.replace("\n", "\n    "));

        String newPrompt = currentResponse + "\n" + observation + "\n\n请继续思考并执行下一步操作。";
        log.info("-".repeat(80));
        log.info("🤖 [LLM] 正在调用 DeepSeek API 进行下一步推理...");
        String newResponse = deepSeekClient.chat(systemPrompt, newPrompt);
        log.info("🤖 [LLM Response] 收到响应:\n{}", newResponse);
        log.info("-".repeat(80));

        return processReActLoop(systemPrompt, newResponse, userId, iteration + 1);
    }

    private String buildToolDescriptions() {
        StringBuilder sb = new StringBuilder();
        for (Tool tool : tools) {
            sb.append("- ").append(tool.getName()).append(": ").append(tool.getDescription())
              .append("\n  参数: ").append(tool.getParameterDescription()).append("\n");
        }
        return sb.toString();
    }

    private String buildSystemPrompt(String toolDescriptions) {
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();
        String weekStart = today.minusDays(dayOfWeek.getValue() - 1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String weekEnd = today.plusDays(7 - dayOfWeek.getValue()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        String[] weekDays = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        String weekDayChinese = weekDays[dayOfWeek.getValue() - 1];

        return """
            你是一个智能学习规划助手，使用 ReAct (Reasoning + Acting) 模式帮助用户管理学习和工作计划。

            ## 当前时间信息：
            - 今天日期: %s (%s)
            - 本周起止: %s 至 %s
            - 重要：所有日期相关的操作都必须使用上述真实日期，不要编造日期！

            ## 可用工具：

            %s

            ## 工具使用规则：
            1. 在使用工具前，必须先进行 Thought 推理
            2. Thought 格式：Thought: [你的推理过程]
            3. Action 格式：Action: 工具名称[参数1=值1, 参数2=值2]
            4. Observation 格式：Observation: [工具执行结果]
            5. 循环执行 Thought → Action → Observation，直到可以给出最终答案
            6. 最终答案格式：Answer: [你的回答]

            ## 注意事项：
            - 每次只能执行一个 Action
            - 必须等待 Observation 后才能进行下一步
            - 如果工具执行失败，重新 Thought 并尝试其他方法
            - 如果工具返回的信息不足，继续 Thought 并调用其他工具
            - 不要编造工具执行结果
            - userId 参数会自动填充，不需要用户提供
            - 日期格式统一使用 yyyy-MM-dd
            - 时间格式统一使用 yyyy-MM-dd HH:mm
            - 创建计划或任务时，必须使用上面提供的真实日期

            ## 常见任务类型：
            - 学习计划 (STUDY)
            - 工作计划 (WORK)
            - 健身计划 (FITNESS)
            - 阅读计划 (READING)
            - 其他 (OTHER)
            """.formatted(
                today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")),
                weekDayChinese,
                weekStart,
                weekEnd,
                toolDescriptions
            );
    }

    private String buildUserPrompt(String userQuery, String userId) {
        return String.format("""
            用户ID: %s

            用户请求：%s

            请开始（严格按照上述格式）：
            """, userId, userQuery);
    }

    private boolean containsAnswer(String response) {
        return ANSWER_PATTERN.matcher(response).find();
    }

    private String extractAnswer(String response) {
        Matcher matcher = ANSWER_PATTERN.matcher(response);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return response;
    }

    private Optional<Action> parseAction(String response) {
        Matcher matcher = ACTION_PATTERN.matcher(response);
        if (matcher.find()) {
            return Optional.of(new Action(matcher.group(1), matcher.group(2)));
        }
        return Optional.empty();
    }

    private Map<String, String> parseActionParams(String paramsStr) {
        Map<String, String> params = new HashMap<>();
        if (paramsStr == null || paramsStr.trim().isEmpty()) {
            return params;
        }

        String[] pairs = paramsStr.split(",");
        for (String pair : pairs) {
            String[] kv = pair.trim().split("=", 2);
            if (kv.length == 2) {
                params.put(kv[0].trim(), kv[1].trim());
            }
        }
        return params;
    }

    private Tool findTool(String name) {
        return tools.stream()
                .filter(t -> t.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    private boolean requiresUserId(Tool tool) {
        return tool.getParameterDescription().contains("userId");
    }

    private String getAvailableToolNames() {
        return tools.stream()
                .map(Tool::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    private record Action(String toolName, String params) {}
}
