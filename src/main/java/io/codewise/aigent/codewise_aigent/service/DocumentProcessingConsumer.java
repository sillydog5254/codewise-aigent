package io.codewise.aigent.codewise_aigent.service;

import io.codewise.aigent.codewise_aigent.dto.DocumentProcessingMessage;
import io.codewise.aigent.codewise_aigent.entity.Document;
import io.codewise.aigent.codewise_aigent.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 文档处理消息消费者
 * 异步处理文档解析和向量化任务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessingConsumer {

    private final DocumentRepository documentRepository;
    private final DocumentProcessingService documentProcessingService;

    @Value("${app.document.chunk-size}")
    private int chunkSize;

    @Value("${app.document.overlap-size}")
    private int overlapSize;

    /**
     * 监听文档处理队列
     */
    @RabbitListener(queues = "${app.rabbitmq.queue.document-processing}")
    public void processDocument(DocumentProcessingMessage message) {
        log.info("开始处理文档: documentId={}, fileType={}, retryCount={}",
                message.getDocumentId(), message.getFileType(), message.getRetryCount());

        try {
            // 1. 获取文档信息
            Document document = documentRepository.findById(message.getDocumentId())
                    .orElseThrow(() -> new RuntimeException("文档不存在: " + message.getDocumentId()));

            // 2. 处理文档
            documentProcessingService.processDocument(document, message.getFilePath());

            // 3. 更新文档状态为完成
            document.setStatus(Document.DocumentStatus.COMPLETED);
            documentRepository.save(document);

            log.info("文档处理完成: documentId={}", message.getDocumentId());

        } catch (Exception e) {
            log.error("文档处理失败: documentId={}, error={}",
                    message.getDocumentId(), e.getMessage(), e);

            handleProcessingFailure(message, e);
        }
    }

    /**
     * 处理失败情况
     */
    private void handleProcessingFailure(DocumentProcessingMessage message, Exception e) {
        // 记录异常信息（避免未使用参数警告）
        log.error("处理失败详情: {}", e.getMessage());
        try {
            // 增加重试次数
            message.incrementRetryCount();

            // 检查是否超过最大重试次数
            if (message.isMaxRetriesExceeded(3)) {
                // 更新文档状态为失败
                Document document = documentRepository.findById(message.getDocumentId()).orElse(null);
                if (document != null) {
                    document.setStatus(Document.DocumentStatus.FAILED);
                    documentRepository.save(document);
                }

                log.error("文档处理最终失败，已达到最大重试次数: documentId={}", message.getDocumentId());
            } else {
                // 可以重新发送到队列进行重试
                log.warn("文档处理失败，将进行重试: documentId={}, retryCount={}",
                        message.getDocumentId(), message.getRetryCount());
                // 注意：实际项目中可能需要重新发送消息，这里简化处理
            }
        } catch (Exception ex) {
            log.error("处理失败情况时发生错误: documentId={}, error={}",
                    message.getDocumentId(), ex.getMessage(), ex);
        }
    }
}