package com.itheima.ai.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.itheima.ai.entity.po.Msg;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class InMemoryChatHistoryRepository implements ChatHistoryRepository {

    private Map<String, List<String>> chatHistory;

    private final ObjectMapper objectMapper;

    private final ChatMemory chatMemory;

    private final ChatMemoryRepository chatMemoryRepository;

    @Override
    public void save(String type, String chatId) {
        List<String> chatIds = chatHistory.computeIfAbsent(type, k -> new ArrayList<>());
        if (chatIds.contains(chatId)) {
            return;
        }
        chatIds.add(chatId);
    }

    @Override
    public List<String> getChatIds(String type) {
        return chatHistory.getOrDefault(type, List.of());
    }

    @Override
    public void remove(String type, String chatId) {
        List<String> chatIds = chatHistory.get(type);
        if (chatIds != null) {
            chatIds.remove(chatId);
            if (chatIds.isEmpty()) {
                chatHistory.remove(type);
            }
        }
    }

    @PostConstruct
    private void init() {
        this.chatHistory = new HashMap<>();
        FileSystemResource historyResource = new FileSystemResource("chat-history.json");
        FileSystemResource memoryResource = new FileSystemResource("chat-memory.json");
        if (!historyResource.exists()) {
            return;
        }
        try {
            Map<String, List<String>> chatIds = this.objectMapper.readValue(
                    historyResource.getInputStream(), new TypeReference<>() {});
            if (chatIds != null) {
                this.chatHistory = chatIds;
            }
            Map<String, List<Msg>> memory = this.objectMapper.readValue(
                    memoryResource.getInputStream(), new TypeReference<>() {});
            if (memory != null) {
                memory.forEach((chatId, msgs) ->
                        chatMemory.add(chatId, msgs.stream().map(Msg::toMessage).toList()));
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @PreDestroy
    private void persistent() {
        String history = toJsonString(this.chatHistory);
        String memory = getMemoryJsonString();
        FileSystemResource historyResource = new FileSystemResource("chat-history.json");
        FileSystemResource memoryResource = new FileSystemResource("chat-memory.json");
        try (
                PrintWriter historyWriter = new PrintWriter(historyResource.getOutputStream(), true, StandardCharsets.UTF_8);
                PrintWriter memoryWriter = new PrintWriter(memoryResource.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            historyWriter.write(history);
            memoryWriter.write(memory);
        } catch (IOException ex) {
            log.error("IOException while saving chat history files.", ex);
            throw new RuntimeException(ex);
        }
    }

    private String getMemoryJsonString() {
        List<String> allIds = chatMemoryRepository.findConversationIds();
        Map<String, List<Msg>> memoryToSave = new HashMap<>();
        for (String chatId : allIds) {
            List<Msg> msgs = chatMemory.get(chatId).stream()
                    .map(Msg::new)
                    .toList();
            if (!msgs.isEmpty()) {
                memoryToSave.put(chatId, msgs);
            }
        }
        return toJsonString(memoryToSave);
    }

    private String toJsonString(Object object) {
        ObjectWriter objectWriter = this.objectMapper.writerWithDefaultPrettyPrinter();
        try {
            return objectWriter.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing to JSON.", e);
        }
    }
}
