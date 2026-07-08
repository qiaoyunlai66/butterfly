package com.joeqiao.butterfly.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.RawContentBlockDeltaEvent;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.TextDelta;
import com.joeqiao.butterfly.config.ChatProperties;
import com.joeqiao.butterfly.model.ChatMessage;
import com.joeqiao.butterfly.model.ChatResponse;
import com.joeqiao.butterfly.session.ChatSession;
import com.joeqiao.butterfly.session.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于 Anthropic 官方 SDK 的聊天服务实现。
 */
@Service
public class ClaudeChatService implements ChatService {

    private static final Logger log = LoggerFactory.getLogger(ClaudeChatService.class);

    private final AnthropicClient client;
    private final ChatProperties props;
    private final SessionManager sessionManager;

    public ClaudeChatService(AnthropicClient client, ChatProperties props, SessionManager sessionManager) {
        this.client = client;
        this.props = props;
        this.sessionManager = sessionManager;
    }

    @Override
    public ChatResponse chat(String sessionId, String message) {
        ChatSession session = sessionManager.getOrCreate(sessionId);
        session.addMessage(new ChatMessage("user", message), props.getChat().getMaxHistory());

        MessageCreateParams params = buildParams(session.getMessages());
        Message response = client.messages().create(params);

        String reply = extractText(response);
        session.addMessage(new ChatMessage("assistant", reply), props.getChat().getMaxHistory());
        return new ChatResponse(session.getId(), reply);
    }

    @Override
    public SseEmitter chatStream(String sessionId, String message) {
        SseEmitter emitter = new SseEmitter(120_000L);
        ChatSession session = sessionManager.getOrCreate(sessionId);
        session.addMessage(new ChatMessage("user", message), props.getChat().getMaxHistory());

        MessageCreateParams params = buildParams(session.getMessages());

        StringBuilder accumulated = new StringBuilder();
        try (StreamResponse<RawMessageStreamEvent> stream = client.messages().createStreaming(params)) {
            stream.stream().forEach(event -> {
                if (event.isContentBlockDelta()) {
                    RawContentBlockDeltaEvent deltaEvent = event.asContentBlockDelta();
                    deltaEvent.delta().text().ifPresent(textDelta -> {
                        String chunk = textDelta.text();
                        accumulated.append(chunk);
                        try {
                            emitter.send(SseEmitter.event().name("delta").data(chunk));
                        } catch (IOException e) {
                            log.warn("SSE send failed: {}", e.getMessage());
                        }
                    });
                }
            });
            emitter.send(SseEmitter.event().name("done").data("[DONE]"));
        } catch (Exception e) {
            log.error("Streaming chat failed", e);
            try {
                emitter.send(SseEmitter.event().name("error").data(e.getMessage()));
            } catch (IOException ignored) { }
            emitter.completeWithError(e);
            return emitter;
        }

        // 保存 assistant 回复到会话历史
        String reply = accumulated.toString();
        if (!reply.isBlank()) {
            session.addMessage(new ChatMessage("assistant", reply), props.getChat().getMaxHistory());
        }
        emitter.complete();
        return emitter;
    }

    private MessageCreateParams buildParams(List<ChatMessage> history) {
        List<MessageParam> params = history.stream()
                .map(ChatMessage::toParam)
                .collect(Collectors.toList());

        MessageCreateParams.Builder builder = MessageCreateParams.builder()
                .model(props.getModel())
                .maxTokens(props.getMaxTokens())
                .temperature(props.getTemperature())
                .messages(params);

        return builder.build();
    }

    private String extractText(Message message) {
        return message.content().stream()
                .filter(block -> block.isText() && block.text().isPresent())
                .map(block -> block.text().get().text())
                .collect(Collectors.joining());
    }
}
