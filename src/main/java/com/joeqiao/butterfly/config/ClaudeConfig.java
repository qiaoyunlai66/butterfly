package com.joeqiao.butterfly.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 注入 Anthropic 官方 SDK 的 client Bean。
 */
@Configuration
@EnableConfigurationProperties(ChatProperties.class)
public class ClaudeConfig {

    @Bean
    public AnthropicClient anthropicClient(ChatProperties props) {
        String key = props.getApiKey();
        if (key == null || key.isBlank() || "YOUR_API_KEY_HERE".equals(key)) {
            // 未配置 API key:用占位符创建 client,应用能启动(聊天功能不可用,但不影响家庭管理)
            key = "placeholder-not-configured";
        }
        return AnthropicOkHttpClient.builder()
                .apiKey(key)
                .timeout(Duration.ofSeconds(120))
                .build();
    }
}
