package io.codewise.aigent.codewise_aigent.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档处理消息DTO
 * 用于在RabbitMQ中传递文档处理任务信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentProcessingMessage {

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 处理开始时间戳
     */
    private Long timestamp;

    /**
     * 重试次数
     */
    private Integer retryCount = 0;

    /**
     * 构造函数 - 基本信息
     */
    public DocumentProcessingMessage(Long documentId, String filePath, String fileType, Long userId) {
        this.documentId = documentId;
        this.filePath = filePath;
        this.fileType = fileType;
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount = this.retryCount + 1;
    }

    /**
     * 检查是否超过最大重试次数
     */
    public boolean isMaxRetriesExceeded(int maxRetries) {
        return this.retryCount >= maxRetries;
    }
}