package com.efficiency.service;

import com.efficiency.entity.ChatMessage;
import com.efficiency.mapper.ChatMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageMapper chatMessageMapper;

    public List<ChatMessage> getChatHistory(String userId) {
        return chatMessageMapper.selectAllByUserId(userId);
    }

    public List<ChatMessage> getRecentChatHistory(String userId, int limit) {
        return chatMessageMapper.selectRecentByUserId(userId, limit);
    }

    @Transactional
    public void saveMessage(String userId, String role, String content) {
        ChatMessage message = new ChatMessage();
        message.setUserId(userId);
        message.setRole(role);
        message.setContent(content);
        chatMessageMapper.insert(message);
    }

    @Transactional
    public void clearChatHistory(String userId) {
        chatMessageMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getUserId, userId));
    }
}
