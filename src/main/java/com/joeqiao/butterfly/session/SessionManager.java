package com.joeqiao.butterfly.session;

import com.joeqiao.butterfly.config.ChatProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存会话存储。定时清理超时会话。
 */
@Component
public class SessionManager {

    private static final Logger log = LoggerFactory.getLogger(SessionManager.class);

    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();
    private final ChatProperties props;

    public SessionManager(ChatProperties props) {
        this.props = props;
    }

    /** 获取或创建会话。sessionId 为空时新建。 */
    public ChatSession getOrCreate(String sessionId) {
        if (sessionId != null && !sessionId.isBlank()) {
            ChatSession existing = sessions.get(sessionId);
            if (existing != null) {
                existing.touch();
                return existing;
            }
        }
        String newId = UUID.randomUUID().toString();
        ChatSession session = new ChatSession(newId);
        sessions.put(newId, session);
        return session;
    }

    public Optional<ChatSession> get(String sessionId) {
        if (sessionId == null) return Optional.empty();
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    /** 每 5 分钟清理一次超时会话。 */
    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void cleanupExpired() {
        int timeoutMin = props.getChat().getSessionTimeoutMinutes();
        Instant cutoff = Instant.now().minus(Duration.ofMinutes(timeoutMin));
        int before = sessions.size();
        sessions.entrySet().removeIf(e -> e.getValue().getLastActiveAt().isBefore(cutoff));
        int removed = before - sessions.size();
        if (removed > 0) {
            log.info("Cleaned up {} expired chat sessions (timeout={}min)", removed, timeoutMin);
        }
    }
}
