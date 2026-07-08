package com.joeqiao.butterfly.session;

import com.joeqiao.butterfly.model.ChatMessage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 单个会话:维护消息历史和最后活动时间。
 * 线程安全:对 messages 的读写都加锁。
 */
public class ChatSession {

    private final String id;
    private final Instant createdAt;
    private volatile Instant lastActiveAt;
    private final List<ChatMessage> messages = new ArrayList<>();

    public ChatSession(String id) {
        this.id = id;
        this.createdAt = Instant.now();
        this.lastActiveAt = this.createdAt;
    }

    public String getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastActiveAt() { return lastActiveAt; }

    /** 返回消息历史的快照(不可变)。 */
    public List<ChatMessage> getMessages() {
        synchronized (messages) {
            return Collections.unmodifiableList(new ArrayList<>(messages));
        }
    }

    /** 追加一条消息,并在超过 maxHistory 时丢弃最早的。 */
    public void addMessage(ChatMessage message, int maxHistory) {
        synchronized (messages) {
            messages.add(message);
            while (messages.size() > maxHistory) {
                messages.remove(0);
            }
            lastActiveAt = Instant.now();
        }
    }

    public void touch() {
        this.lastActiveAt = Instant.now();
    }
}
