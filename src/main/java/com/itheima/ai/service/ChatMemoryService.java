package com.itheima.ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 会话记忆管理服务
 * 封装 ChatMemory 和 ChatMemoryRepository，提供会话的 CRUD 操作
 */
@Service
@RequiredArgsConstructor
public class ChatMemoryService {

    private final ChatMemory chatMemory;
    private final ChatMemoryRepository chatMemoryRepository;

    /**
     * 生成一个新的会话 ID
     */
    public String createConversationId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    /**
     * 创建新会话（写入空记录，使其出现在会话列表中）
     */
    public void createConversation(String conversationId) {
        chatMemoryRepository.saveAll(conversationId, List.of());
    }

    /**
     * 获取指定会话的所有历史消息
     */
    public List<Message> getMessages(String conversationId) {
        return chatMemory.get(conversationId);
    }

    /**
     * 清除指定会话的记忆
     */
    public void clearConversation(String conversationId) {
        chatMemory.clear(conversationId);
    }

    /**
     * 删除指定会话（从持久化存储中移除）
     */
    public void deleteConversation(String conversationId) {
        chatMemory.clear(conversationId);
        chatMemoryRepository.deleteByConversationId(conversationId);
    }

    /**
     * 列出所有活跃会话 ID
     */
    public List<String> listConversationIds() {
        return chatMemoryRepository.findConversationIds();
    }
}
