package io.codewise.aigent.codewise_aigent.controller;

import io.codewise.aigent.codewise_aigent.service.DocumentProcessingProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * 知识库管理控制器
 * 提供文档上传和管理相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    // 响应常量
    private static final String SUCCESS_KEY = "success";
    private static final String ERROR_KEY = "error";
    private static final String MESSAGE_KEY = "message";
    private static final String DOCUMENT_ID_KEY = "documentId";
    private static final String FILE_NAME_KEY = "fileName";
    private static final String STATUS_KEY = "status";

    private final DocumentProcessingProducer documentProcessingProducer;

    // 文件存储路径
    private static final String UPLOAD_DIR = "uploads/documents/";

    /**
     * 文档上传接口
     * POST /api/v1/knowledge/upload
     *
     * 使用multipart/form-data格式上传文件
     * 支持的文件类型：.md, .txt, .pdf等
     *
     * 响应示例：
     * {
     * "documentId": 123,
     * "fileName": "alibaba-java-style-guide.md",
     * "status": "PROCESSING",
     * "message": "文件已接收，正在后台进行异步处理。"
     * }
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", required = false) Long userId) {

        log.info("收到文档上传请求: 文件名={}, 大小={}, 用户ID={}",
                file.getOriginalFilename(), file.getSize(), userId);

        try {
            // 1. 参数校验
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "文件不能为空"));
            }

            if (file.getSize() > 10 * 1024 * 1024) { // 10MB限制
                return ResponseEntity.badRequest()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "文件大小超过10MB限制"));
            }

            // 2. 文件类型校验
            String fileName = file.getOriginalFilename();
            if (!isValidFileType(fileName)) {
                return ResponseEntity.badRequest()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "不支持的文件类型，仅支持.md, .txt, .pdf"));
            }

            // 3. 保存文件到本地
            String savedFileName = saveFile(file);
            log.debug("文件保存成功: {}", savedFileName);

            // 4. 创建文档记录（这里简化，实际需要保存到数据库）
            Long documentId = createDocumentRecord(fileName, userId);

            // 5. 发送异步处理消息
            documentProcessingProducer.sendDocumentProcessingTask(
                    documentId,
                    UPLOAD_DIR + savedFileName,
                    getFileType(fileName),
                    userId);

            // 6. 返回响应
            Map<String, Object> response = Map.of(
                    DOCUMENT_ID_KEY, documentId,
                    FILE_NAME_KEY, fileName,
                    STATUS_KEY, "PROCESSING",
                    MESSAGE_KEY, "文件已接收，正在后台进行异步处理。");

            log.info("文档上传成功: documentId={}", documentId);
            return ResponseEntity.accepted().body(response);

        } catch (Exception e) {
            log.error("文档上传失败", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "文件上传失败: " + e.getMessage()));
        }
    }

    /**
     * 获取文档状态
     * GET /api/v1/knowledge/documents/{documentId}/status
     */
    @GetMapping("/documents/{documentId}/status")
    public ResponseEntity<Map<String, Object>> getDocumentStatus(@PathVariable Long documentId) {
        log.info("查询文档状态: documentId={}", documentId);

        try {
            // 这里简化处理，实际需要从数据库查询
            Map<String, Object> response = Map.of(
                    DOCUMENT_ID_KEY, documentId,
                    STATUS_KEY, "COMPLETED", // 模拟状态
                    MESSAGE_KEY, "文档处理完成");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("查询文档状态失败: documentId={}", documentId, e);
            return ResponseEntity.internalServerError()
                    .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "查询失败"));
        }
    }

    /**
     * 保存文件到本地
     */
    private String saveFile(MultipartFile file) throws IOException {
        // 确保上传目录存在
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        String uniqueFileName = UUID.randomUUID().toString() + "." + fileExtension;

        // 保存文件
        Path filePath = uploadPath.resolve(uniqueFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return uniqueFileName;
    }

    /**
     * 创建文档记录
     * 这里简化处理，实际项目中需要保存到数据库
     */
    private Long createDocumentRecord(String fileName, Long userId) {
        // 记录参数（避免未使用参数警告）
        log.debug("创建文档记录: fileName={}, userId={}", fileName, userId);

        // 生成模拟的文档ID
        return System.currentTimeMillis();
    }

    /**
     * 校验文件类型
     */
    private boolean isValidFileType(String fileName) {
        if (fileName == null)
            return false;

        String extension = getFileExtension(fileName).toLowerCase();
        return extension.equals("md") || extension.equals("txt") || extension.equals("pdf");
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null)
            return "";
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1) : "";
    }

    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return switch (extension) {
            case "md" -> "markdown";
            case "txt" -> "text";
            case "pdf" -> "pdf";
            default -> "unknown";
        };
    }
}