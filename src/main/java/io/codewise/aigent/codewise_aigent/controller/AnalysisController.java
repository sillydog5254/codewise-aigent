package io.codewise.aigent.codewise_aigent.controller;

import io.codewise.aigent.codewise_aigent.service.CodeAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 代码分析控制器
 * 提供代码分析相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    // 响应常量
    private static final String SUCCESS_KEY = "success";
    private static final String ERROR_KEY = "error";

    private final CodeAnalysisService codeAnalysisService;

    /**
     * 代码分析接口
     * POST /api/v1/analysis
     *
     * 请求体示例：
     * {
     * "code": "public class Example { public static void main(String[] args) {
     * System.out.println(\"Hello\"); } }"
     * }
     *
     * 响应示例：
     * {
     * "success": true,
     * "summary": "代码分析综合报告...",
     * "logicAndQualityReport": {
     * "content": "逻辑分析详细报告..."
     * },
     * "standardAndStyleReport": {
     * "content": "规范分析详细报告..."
     * }
     * }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> analyzeCode(@RequestBody AnalysisRequest request) {
        log.info("收到代码分析请求，代码长度: {}", request.getCode() != null ? request.getCode().length() : 0);

        try {
            // 参数校验
            if (request.getCode() == null || request.getCode().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "代码内容不能为空"));
            }

            if (request.getCode().length() > 50000) {
                return ResponseEntity.badRequest()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "代码长度超过限制（50KB）"));
            }

            // 执行分析
            CodeAnalysisService.AnalysisResult result = codeAnalysisService.analyzeCode(
                    request.getCode(),
                    request.getUserId());

            if (result.isSuccess()) {
                log.info("代码分析成功完成");
                return ResponseEntity.ok(result.toApiResponse());
            } else {
                log.warn("代码分析失败: {}", result.getErrorMessage());
                return ResponseEntity.internalServerError()
                        .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, result.getErrorMessage()));
            }

        } catch (Exception e) {
            log.error("代码分析接口异常", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of(SUCCESS_KEY, false, ERROR_KEY, "服务器内部错误"));
        }
    }

    /**
     * 健康检查接口
     * GET /api/v1/analysis/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "CodeWise AIgent Analysis Service",
                "timestamp", System.currentTimeMillis()));
    }

    /**
     * 分析请求DTO
     */
    public static class AnalysisRequest {
        private String code;
        private Long userId;

        // Getters and Setters
        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }
    }
}