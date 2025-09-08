package io.codewise.aigent.codewise_aigent.service;

import io.codewise.aigent.codewise_aigent.entity.Document;
import io.codewise.aigent.codewise_aigent.exception.DocumentProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 文档处理服务
 * 负责文档的解析、分块和向量化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessingService {

    /**
     * 处理文档
     * 
     * @param document 文档实体
     * @param filePath 文件路径
     */
    public void processDocument(Document document, String filePath) {
        try {
            log.info("开始处理文档: id={}, fileName={}", document.getId(), document.getFileName());

            // 1. 读取文件内容
            String content = readFileContent(filePath);
            log.debug("文件内容长度: {} 字符", content.length());

            // 2. 分割文档为块
            List<String> chunks = splitDocument(content);
            log.info("文档分割为 {} 个块", chunks.size());

            // 3. 处理每个块（这里暂时只记录日志，实际需要向量化）
            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                log.debug("处理块 {}: 长度={}", i + 1, chunk.length());

                // 未来扩展：调用向量化服务
                // 未来扩展：保存到DocumentChunk表
            }

            log.info("文档处理完成: id={}", document.getId());

        } catch (Exception e) {
            log.error("文档处理失败: id={}, error={}", document.getId(), e.getMessage(), e);
            throw new DocumentProcessingException("文档处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 读取文件内容
     */
    private String readFileContent(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.readString(path);
    }

    /**
     * 分割文档为块
     * 简单的基于字符数的分割，实际项目中可以使用更智能的分块策略
     */
    private List<String> splitDocument(String content) {
        // 这里使用简单的分块策略
        // 实际项目中可以根据文档结构进行更智能的分块

        int chunkSize = 1000; // 默认块大小
        int overlapSize = 200; // 重叠大小

        // 未来扩展：从配置文件读取chunkSize和overlapSize

        // 简单的字符分割（实际项目需要更复杂的分块逻辑）
        List<String> chunks = new java.util.ArrayList<>();

        int start = 0;
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            String chunk = content.substring(start, end);
            chunks.add(chunk);

            // 计算下一个块的开始位置（考虑重叠）
            start = end - overlapSize;
            if (start >= content.length()) {
                break;
            }
        }

        return chunks;
    }
}