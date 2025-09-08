package io.codewise.aigent.codewise_aigent.service;

import io.codewise.aigent.codewise_aigent.entity.AnalysisHistory;
import io.codewise.aigent.codewise_aigent.entity.User;
import io.codewise.aigent.codewise_aigent.repository.AnalysisHistoryRepository;
import io.codewise.aigent.codewise_aigent.tool.CodeLogicAndQualityTool;
import io.codewise.aigent.codewise_aigent.tool.CodeStyleAndStandardTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 代码分析服务
 * 整合多个分析工具，提供统一的代码分析接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeAnalysisService {

    private final CodeLogicAndQualityTool logicTool;
    private final CodeStyleAndStandardTool styleTool;
    private final AnalysisHistoryRepository analysisHistoryRepository;

    /**
     * 执行完整的代码分析
     * 
     * @param code   Java代码字符串
     * @param userId 用户ID（可选）
     * @return 分析结果
     */
    public AnalysisResult analyzeCode(String code, Long userId) {
        log.info("开始执行代码分析，代码长度: {}, 用户ID: {}", code.length(), userId);

        long startTime = System.currentTimeMillis();

        try {
            // 1. 执行逻辑和质量分析
            String logicReport = logicTool.analyzeCodeLogicAndQuality(code);
            log.debug("逻辑分析完成");

            // 2. 执行规范和风格分析
            String styleReport = styleTool.analyzeCodeStyleAndStandard(code);
            log.debug("规范分析完成");

            // 3. 生成综合报告
            String summaryReport = generateSummaryReport(logicReport, styleReport);
            log.debug("综合报告生成完成");

            // 4. 保存分析历史（如果有用户ID）
            if (userId != null) {
                saveAnalysisHistory(code, summaryReport, userId);
            }

            long endTime = System.currentTimeMillis();
            log.info("代码分析完成，耗时: {}ms", (endTime - startTime));

            return AnalysisResult.success(summaryReport, logicReport, styleReport);

        } catch (Exception e) {
            log.error("代码分析失败", e);
            return AnalysisResult.failure("分析过程中发生错误: " + e.getMessage());
        }
    }

    /**
     * 执行完整的代码分析（无用户ID）
     * 
     * @param code Java代码字符串
     * @return 分析结果
     */
    public AnalysisResult analyzeCode(String code) {
        return analyzeCode(code, null);
    }

    /**
     * 生成综合报告
     */
    private String generateSummaryReport(String logicReport, String styleReport) {
        // 记录参数使用（避免未使用参数警告）
        log.debug("生成综合报告，逻辑报告长度: {}, 规范报告长度: {}",
                logicReport.length(), styleReport.length());
        StringBuilder summary = new StringBuilder();
        summary.append("# 代码分析综合报告\n\n");

        // 总体评价
        summary.append("## 总体评价\n\n");
        summary.append("本次分析涵盖了代码的**逻辑质量**和**规范风格**两个维度，");
        summary.append("提供了全面的改进建议。\n\n");

        // 分析概览
        summary.append("## 分析概览\n\n");
        summary.append("- ✅ **逻辑与质量分析**: 检查代码的正确性、性能和安全性\n");
        summary.append("- ✅ **规范与风格分析**: 基于编码标准检查代码质量\n");
        summary.append("- 📊 **分析维度**: 涵盖命名、格式、注释、最佳实践等\n\n");

        // 建议优先级
        summary.append("## 改进建议优先级\n\n");
        summary.append("1. **高优先级**: 修复可能导致错误的逻辑问题\n");
        summary.append("2. **中优先级**: 改进代码规范和可读性\n");
        summary.append("3. **低优先级**: 优化性能和最佳实践\n\n");

        // 详细报告引用
        summary.append("## 详细分析报告\n\n");
        summary.append("请查看以下详细分析结果：\n\n");
        summary.append("### 逻辑与质量分析\n");
        summary.append("[查看详细逻辑分析报告](#logic-report)\n\n");
        summary.append("### 规范与风格分析\n");
        summary.append("[查看详细规范分析报告](#style-report)\n\n");

        return summary.toString();
    }

    /**
     * 保存分析历史
     */
    private void saveAnalysisHistory(String code, String report, Long userId) {
        try {
            // 这里简化处理，实际项目中需要从数据库获取User对象
            User user = new User();
            user.setId(userId);

            AnalysisHistory history = new AnalysisHistory(user, code, report);
            analysisHistoryRepository.save(history);

            log.debug("分析历史保存成功，用户ID: {}", userId);
        } catch (Exception e) {
            log.warn("保存分析历史失败: {}", e.getMessage());
        }
    }

    /**
     * 分析结果类
     */
    public static class AnalysisResult {
        private final boolean success;
        private final String summaryReport;
        private final String logicReport;
        private final String styleReport;
        private final String errorMessage;

        private AnalysisResult(boolean success, String summaryReport, String logicReport,
                String styleReport, String errorMessage) {
            this.success = success;
            this.summaryReport = summaryReport;
            this.logicReport = logicReport;
            this.styleReport = styleReport;
            this.errorMessage = errorMessage;
        }

        public static AnalysisResult success(String summaryReport, String logicReport, String styleReport) {
            return new AnalysisResult(true, summaryReport, logicReport, styleReport, null);
        }

        public static AnalysisResult failure(String errorMessage) {
            return new AnalysisResult(false, null, null, null, errorMessage);
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public String getSummaryReport() {
            return summaryReport;
        }

        public String getLogicReport() {
            return logicReport;
        }

        public String getStyleReport() {
            return styleReport;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        /**
         * 转换为API响应格式
         */
        public Map<String, Object> toApiResponse() {
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);

            if (success) {
                response.put("summary", summaryReport);
                response.put("logicAndQualityReport", Map.of("content", logicReport));
                response.put("standardAndStyleReport", Map.of("content", styleReport));
            } else {
                response.put("error", errorMessage);
            }

            return response;
        }
    }
}