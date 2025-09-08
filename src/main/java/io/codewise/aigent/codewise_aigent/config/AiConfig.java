package io.codewise.aigent.codewise_aigent.config;

import org.springframework.context.annotation.Configuration;

/**
 * Spring AI配置类
 * 配置ChatClient和EmbeddingClient用于OpenRouter
 *
 * 由于依赖版本问题，暂时使用占位符配置
 * 后续扩展需要：
 * 1. 确认正确的Spring AI依赖版本
 * 2. 配置OpenRouter API连接
 * 3. 设置ChatClient和EmbeddingClient
 */
@Configuration
public class AiConfig {

    // 未来扩展：实现AI配置
    // @Bean
    // public ChatClient chatClient() { ... }

    // 未来扩展：实现Embedding配置
    // @Bean
    // public EmbeddingClient embeddingClient() { ... }
}