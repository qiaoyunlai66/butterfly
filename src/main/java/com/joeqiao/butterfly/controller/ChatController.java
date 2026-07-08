package com.joeqiao.butterfly.controller;

import com.joeqiao.butterfly.model.ChatRequest;
import com.joeqiao.butterfly.model.ChatResponse;
import com.joeqiao.butterfly.service.ChatService;
import com.joeqiao.butterfly.session.ChatSession;
import com.joeqiao.butterfly.session.SessionManager;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * 聊天 REST 接口。
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final SessionManager sessionManager;

    public ChatController(ChatService chatService, SessionManager sessionManager) {
        this.chatService = chatService;
        this.sessionManager = sessionManager;
    }

    /** 同步聊天。 */
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.chat(request.getSessionId(), request.getMessage());
    }

    /** 流式聊天 (SSE)。 */
    @PostMapping(path = "/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody ChatRequest request) {
        return chatService.chatStream(request.getSessionId(), request.getMessage());
    }

    /** 查看会话历史。 */
    @GetMapping("/sessions/{id}")
    public ResponseEntity<List<com.joeqiao.butterfly.model.ChatMessage>> getSession(@PathVariable String id) {
        return sessionManager.get(id)
                .map(ChatSession::getMessages)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** 清除会话。 */
    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable String id) {
        sessionManager.remove(id);
        return ResponseEntity.noContent().build();
    }

    /** 健康检查。 */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
