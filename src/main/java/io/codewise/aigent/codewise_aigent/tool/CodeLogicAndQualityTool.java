package io.codewise.aigent.codewise_aigent.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 代码逻辑和质量检查工具
 * 分析代码的逻辑正确性和质量问题
 */
@Slf4j
@Service
public class CodeLogicAndQualityTool {

    /**
     * 分析代码的逻辑和质量
     * 
     * @param code Java代码字符串
     * @return 分析报告
     */
    public String analyzeCodeLogicAndQuality(String code) {
        log.info("开始分析代码逻辑和质量，代码长度: {}", code.length());

        StringBuilder report = new StringBuilder();
        report.append("# 代码逻辑与质量分析报告\n\n");

        // 1. 基本代码检查
        report.append("## 基本检查\n");
        report.append(performBasicChecks(code));

        // 2. 逻辑问题检查
        report.append("\n## 逻辑问题检查\n");
        report.append(performLogicChecks(code));

        // 3. 性能问题检查
        report.append("\n## 性能问题检查\n");
        report.append(performPerformanceChecks(code));

        // 4. 安全性检查
        report.append("\n## 安全性检查\n");
        report.append(performSecurityChecks(code));

        log.info("代码逻辑和质量分析完成");
        return report.toString();
    }

    /**
     * 基本代码检查
     */
    private String performBasicChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查空指针风险
        if (code.contains("== null") || code.contains("!= null")) {
            result.append("- ⚠️  发现空值检查，可能存在空指针风险\n");
        } else {
            result.append("- ✅ 未发现明显的空指针风险\n");
        }

        // 检查异常处理
        if (code.contains("try") && code.contains("catch")) {
            result.append("- ✅ 包含异常处理\n");
        } else {
            result.append("- ⚠️  未发现异常处理，建议添加\n");
        }

        // 检查代码长度
        if (code.length() > 1000) {
            result.append("- ⚠️  代码较长，建议拆分为多个方法\n");
        } else {
            result.append("- ✅ 代码长度适中\n");
        }

        return result.toString();
    }

    /**
     * 逻辑问题检查
     */
    private String performLogicChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查循环条件
        if (code.contains("for") || code.contains("while")) {
            result.append("- 🔍 发现循环结构，检查循环条件是否正确\n");
        }

        // 检查条件语句
        if (code.contains("if")) {
            result.append("- 🔍 发现条件语句，确保分支覆盖完整\n");
        }

        // 检查方法调用
        long methodCalls = code.chars().filter(ch -> ch == '(').count();
        if (methodCalls > 10) {
            result.append("- ⚠️  方法调用较多，注意调用链的复杂性\n");
        }

        return result.toString();
    }

    /**
     * 性能问题检查
     */
    private String performPerformanceChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查大数据结构操作
        if (code.contains("List") || code.contains("Map") || code.contains("Set")) {
            result.append("- 🔍 发现集合操作，检查是否需要优化\n");
        }

        // 检查字符串操作
        if (code.contains("+") && code.contains("String")) {
            result.append("- ⚠️  发现字符串拼接，考虑使用StringBuilder\n");
        }

        // 检查I/O操作
        if (code.contains("File") || code.contains("Stream")) {
            result.append("- 🔍 发现I/O操作，确保正确关闭资源\n");
        }

        return result.toString();
    }

    /**
     * 安全性检查
     */
    private String performSecurityChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查SQL注入风险
        if (code.contains("sql") || code.contains("SQL")) {
            result.append("- ⚠️  发现SQL操作，检查是否存在注入风险\n");
        }

        // 检查输入验证
        if (!code.contains("validate") && !code.contains("check")) {
            result.append("- ⚠️  未发现输入验证，建议添加\n");
        }

        // 检查敏感信息
        if (code.contains("password") || code.contains("token")) {
            result.append("- 🔒 发现敏感信息处理，确保安全存储\n");
        }

        return result.toString();
    }
}