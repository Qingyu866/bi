package com.efficiency.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.efficiency.common.response.Result;
import com.efficiency.dto.request.AIChatRequest;
import com.efficiency.dto.request.AIGeneratePlanRequest;
import com.efficiency.dto.request.AITaskBreakdownRequest;
import com.efficiency.dto.response.ChatMessageResponse;
import com.efficiency.entity.ChatMessage;
import com.efficiency.service.ChatMessageService;
import com.efficiency.service.Langchain4jAgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "AI智能规划")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final Langchain4jAgentService langchain4jAgentService;
    private final ChatMessageService chatMessageService;

    @PostMapping("/chat")
    @Operation(summary = "AI对话")
    public Result<ChatMessageResponse> chat(@Valid @RequestBody AIChatRequest request) {
        String userId = StpUtil.getLoginIdAsString();
        
        chatMessageService.saveMessage(userId, "user", request.getQuery());
        
        String response = langchain4jAgentService.process(request.getQuery(), userId);
        
        chatMessageService.saveMessage(userId, "assistant", response);
        
        ChatMessageResponse responseDto = new ChatMessageResponse();
        responseDto.setRole("assistant");
        responseDto.setContent(response);
        return Result.success(responseDto);
    }

    @GetMapping("/history")
    @Operation(summary = "获取对话历史")
    public Result<List<ChatMessageResponse>> getChatHistory() {
        String userId = StpUtil.getLoginIdAsString();
        
        List<ChatMessage> messages = chatMessageService.getChatHistory(userId);
        List<ChatMessageResponse> responseList = messages.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return Result.success(responseList);
    }

    @DeleteMapping("/history")
    @Operation(summary = "清空对话历史")
    public Result<Void> clearChatHistory() {
        String userId = StpUtil.getLoginIdAsString();
        chatMessageService.clearChatHistory(userId);
        return Result.success();
    }

    @PostMapping("/plan/generate")
    @Operation(summary = "AI生成计划")
    public Result<Map<String, String>> generatePlan(@Valid @RequestBody AIGeneratePlanRequest request) {
        String prompt = "请帮我根据以下描述生成一个学习/工作计划：" + request.getDescription();
        String response = langchain4jAgentService.process(prompt);
        return Result.success(Map.of("response", response));
    }

    @PostMapping("/task/breakdown")
    @Operation(summary = "AI任务分解")
    public Result<Map<String, String>> breakdownTask(@Valid @RequestBody AITaskBreakdownRequest request) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("请帮我将以下任务分解为具体的子任务：").append(request.getTaskDescription());

        if (request.getPlanId() != null) {
            promptBuilder.append("。计划ID为：").append(request.getPlanId()).append("，请使用create_task工具创建子任务。");
        }

        String response = langchain4jAgentService.process(promptBuilder.toString());
        return Result.success(Map.of("response", response));
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(message.getId());
        response.setRole(message.getRole());
        response.setContent(message.getContent());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }
}
