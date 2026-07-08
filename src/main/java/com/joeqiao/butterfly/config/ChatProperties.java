package com.joeqiao.butterfly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 聊天相关配置。绑定 application.yml 中 claude.* 与 chat.* 段。
 */
@ConfigurationProperties(prefix = "claude")
public class ChatProperties {

    private String apiKey;
    private String model = "claude-sonnet-4-5-20250929";
    private int maxTokens = 1024;
    private double temperature = 0.7;

    private Chat chat = new Chat();

    public static class Chat {
        private int sessionTimeoutMinutes = 30;
        private int maxHistory = 50;

        public int getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
        public void setSessionTimeoutMinutes(int sessionTimeoutMinutes) { this.sessionTimeoutMinutes = sessionTimeoutMinutes; }
        public int getMaxHistory() { return maxHistory; }
        public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
    }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getMaxTokens() { return maxTokens; }
    public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public Chat getChat() { return chat; }
    public void setChat(Chat chat) { this.chat = chat; }
}
