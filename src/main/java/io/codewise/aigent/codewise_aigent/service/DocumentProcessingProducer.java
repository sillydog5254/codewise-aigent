package io.codewise.aigent.codewise_aigent.service;

import io.codewise.aigent.codewise_aigent.dto.DocumentProcessingMessage;
import io.codewise.aigent.codewise_aigent.exception.DocumentProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 文档处理消息生产者
 * 负责将文档处理任务发送到RabbitMQ队列
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessingProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange.document}")
    private String documentExchange;

    @Value("${app.rabbitmq.routing-key.process}")
    private String processRoutingKey;

    /**
     * 发送文档处理任务到队列
     * 
     * @param message 文档处理消息
     */
    public void sendDocumentProcessingTask(DocumentProcessingMessage message) {
        try {
            log.info("发送文档处理任务到队列: documentId={}, fileType={}",
                    message.getDocumentId(), message.getFileType());

            rabbitTemplate.convertAndSend(
                    documentExchange,
                    processRoutingKey,
                    message);

            log.info("文档处理任务发送成功: documentId={}", message.getDocumentId());
        } catch (Exception e) {
            log.error("发送文档处理任务失败: documentId={}, error={}",
                    message.getDocumentId(), e.getMessage(), e);
            throw new DocumentProcessingException("发送文档处理任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 发送文档处理任务（简化版本）
     * 
     * @param documentId 文档ID
     * @param filePath   文件路径
     * @param fileType   文件类型
     * @param userId     用户ID
     */
    public void sendDocumentProcessingTask(Long documentId, String filePath, String fileType, Long userId) {
        DocumentProcessingMessage message = new DocumentProcessingMessage(documentId, filePath, fileType, userId);
        sendDocumentProcessingTask(message);
    }
}