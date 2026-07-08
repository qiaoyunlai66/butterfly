package com.joeqiao.butterfly.model;

import com.anthropic.models.messages.MessageParam;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 一条对话消息。role 为 user / assistant,content 为文本。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatMessage {

    private String role;
    private String content;

    public ChatMessage() { }

    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    /** 转换为 Anthropic SDK 的 MessageParam。 */
    public MessageParam toParam() {
        if ("assistant".equalsIgnoreCase(role)) {
            return MessageParam.builder()
                    .role(MessageParam.Role.ASSISTANT)
                    .content(content)
                    .build();
        }
        return MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(content)
                .build();
    }
}
