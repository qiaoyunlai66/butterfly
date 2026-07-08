package com.joeqiao.butterfly.service;

import com.joeqiao.butterfly.model.ChatResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 聊天服务接口。
 */
public interface ChatService {

    /** 同步聊天:返回完整回复。 */
    ChatResponse chat(String sessionId, String message);

    /** 流式聊天:通过 SSE 逐 token 推送,返回 SseEmitter。 */
    SseEmitter chatStream(String sessionId, String message);
}
