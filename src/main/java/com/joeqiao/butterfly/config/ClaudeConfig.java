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
        if (props.getApiKey() == null || props.getApiKey().isBlank()
                || "YOUR_API_KEY_HERE".equals(props.getApiKey())) {
            throw new IllegalStateException(
                    "Claude API key not configured. Set CLAUDE_API_KEY environment variable.");
        }
        return AnthropicOkHttpClient.builder()
                .apiKey(props.getApiKey())
                .timeout(Duration.ofSeconds(120))
                .build();
    }
}
