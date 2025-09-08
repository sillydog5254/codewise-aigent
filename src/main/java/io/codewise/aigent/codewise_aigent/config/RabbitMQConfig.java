package io.codewise.aigent.codewise_aigent.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 配置队列、交换机和消息转换器
 */
@Configuration
public class RabbitMQConfig {

    // 队列名称
    @Value("${app.rabbitmq.queue.document-processing}")
    private String documentProcessingQueue;

    // 交换机名称
    @Value("${app.rabbitmq.exchange.document}")
    private String documentExchange;

    // 路由键
    @Value("${app.rabbitmq.routing-key.process}")
    private String processRoutingKey;

    /**
     * 文档处理队列
     */
    @Bean
    public Queue documentProcessingQueue() {
        return QueueBuilder.durable(documentProcessingQueue)
                .withArgument("x-max-retries", 3) // 最大重试次数
                .build();
    }

    /**
     * 文档交换机
     */
    @Bean
    public DirectExchange documentExchange() {
        return new DirectExchange(documentExchange);
    }

    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding documentProcessingBinding() {
        return BindingBuilder.bind(documentProcessingQueue())
                .to(documentExchange())
                .with(processRoutingKey);
    }

    /**
     * 消息转换器 - 使用JSON格式
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate配置
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}