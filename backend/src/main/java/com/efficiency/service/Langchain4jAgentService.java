package com.efficiency.service;

import com.efficiency.entity.ChatMessage;
import com.efficiency.service.langchain.DateTools;
import com.efficiency.service.langchain.PlanningAssistant;
import com.efficiency.service.langchain.PlanTools;
import com.efficiency.service.langchain.TaskTools;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class Langchain4jAgentService {

    private final ChatLanguageModel chatModel;
    private final PlanTools planTools;
    private final TaskTools taskTools;
    private final DateTools dateTools;
    private final ChatMessageService chatMessageService;
    
    private PlanningAssistant planningAssistant;

    @PostConstruct
    public void init() {
        planningAssistant = AiServices.builder(PlanningAssistant.class)
                .chatLanguageModel(chatModel)
                .tools(planTools, taskTools, dateTools)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                .build();
        log.info("PlanningAssistant initialized successfully");
    }

    public String process(String userQuery) {
        return process(userQuery, null);
    }

    public String process(String userQuery, String userId) {
        log.info("\n" + "=".repeat(80));
        log.info("🚀 [Langchain4j Agent] 开始处理用户请求");
        log.info("📝 用户ID: {}", userId);
        log.info("📝 用户问题: {}", userQuery);
        log.info("=".repeat(80));

        String historyContext = buildHistoryContext(userId);

        String prompt = String.format("""
            用户ID: %s
            
            %s
            
            用户请求：%s
            
            你是一个智能效率助手，请根据用户请求调用相应的工具来完成任务。
            
            ## 核心能力
            
            ### 1. 状态感知
            - 如果用户提到身体不适（感冒、生病、疲劳等），请主动调整计划
            - 如果用户提到特殊事件（会议、约会、紧急事务等），请重新安排时间
            - 关注用户的情绪和精力状态，给出合理建议
            - 记住用户之前告诉你的信息，在后续对话中要体现你记得这些信息
            
            ### 2. 计划调整
            - 当用户状态变化时，先查询今天的计划和任务
            - 根据状态调整：减少任务数量、降低优先级、缩短时长、增加休息时间
            - 如果需要修改已有任务，可以先删除再重新创建
            
            ### 3. 时间管理
            - 创建任务前，确保时间段不与已有任务重叠
            - 任务之间建议留有10-15分钟的缓冲时间
            - 生病时建议任务时长减半，增加休息间隔
            
            ## 工具使用规则
            
            1. **日期查询**：如果涉及日期，先调用日期工具获取当前信息
            2. **计划查询**：调整计划前，先查询用户今天的计划
            3. **任务查询**：查看计划下的具体任务
            4. **创建任务**：确保时间不冲突
            5. **删除任务**：如需调整，可删除后重新创建
            
            ## 特殊场景处理
            
            - 用户生病：建议休息为主，保留必要任务，降低强度
            - 用户疲劳：减少任务量，增加休息时间
            - 用户忙碌：优先处理重要紧急任务，推迟其他任务
            - 用户想放松：安排轻松的活动，减少工作类任务
            """, userId, historyContext, userQuery);

        log.info("🤖 [Langchain4j] 正在调用模型...");
        long startTime = System.currentTimeMillis();
        
        String response = planningAssistant.chat(userId, prompt);
        
        long endTime = System.currentTimeMillis();
        log.info("🤖 [Langchain4j] 响应完成，耗时: {}ms", endTime - startTime);
        log.info("\n" + "🎉 ".repeat(20));
        log.info("✅ [Final Answer] 最终答案:\n    {}", response.replace("\n", "\n    "));
        log.info("🎉 ".repeat(20));

        return response;
    }

    private String buildHistoryContext(String userId) {
        if (userId == null) {
            return "";
        }
        
        List<ChatMessage> history = chatMessageService.getRecentChatHistory(userId, 10);
        if (history.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("## 之前的对话记录（请记住这些信息）：\n");
        for (ChatMessage msg : history) {
            String role = "user".equals(msg.getRole()) ? "用户" : "AI";
            sb.append("- ").append(role).append(": ").append(msg.getContent()).append("\n");
        }
        sb.append("\n");
        return sb.toString();
    }
}
