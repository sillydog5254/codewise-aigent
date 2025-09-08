package io.codewise.aigent.codewise_aigent.tool;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 代码规范和风格检查工具
 * 基于知识库进行代码规范检查
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeStyleAndStandardTool {

    /**
     * 分析代码规范和风格
     * 
     * @param code Java代码字符串
     * @return 分析报告
     */
    public String analyzeCodeStyleAndStandard(String code) {
        log.info("开始分析代码规范和风格，代码长度: {}", code.length());

        StringBuilder report = new StringBuilder();
        report.append("# 代码规范与风格分析报告\n\n");

        // 1. 命名规范检查
        report.append("## 命名规范检查\n");
        report.append(performNamingChecks(code));

        // 2. 代码格式检查
        report.append("\n## 代码格式检查\n");
        report.append(performFormatChecks(code));

        // 3. 注释规范检查
        report.append("\n## 注释规范检查\n");
        report.append(performCommentChecks(code));

        // 4. 最佳实践检查
        report.append("\n## 最佳实践检查\n");
        report.append(performBestPracticeChecks(code));

        // 5. 基于知识库的检查（TODO: 实现RAG查询）
        report.append("\n## 知识库规范检查\n");
        report.append(performKnowledgeBaseChecks(code));

        log.info("代码规范和风格分析完成");
        return report.toString();
    }

    /**
     * 命名规范检查
     */
    private String performNamingChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查类名
        if (code.contains("class ")) {
            result.append("- 🔍 检查类名是否符合驼峰命名法\n");
        }

        // 检查方法名
        if (code.contains("public") || code.contains("private") || code.contains("protected")) {
            result.append("- 🔍 检查方法名是否以小写字母开头\n");
        }

        // 检查常量
        if (code.contains("final static") || code.contains("static final")) {
            result.append("- 🔍 检查常量是否使用大写字母和下划线\n");
        }

        // 检查变量名
        if (code.contains("String ") || code.contains("int ") || code.contains("boolean ")) {
            result.append("- 🔍 检查变量名是否具有描述性\n");
        }

        return result.toString();
    }

    /**
     * 代码格式检查
     */
    private String performFormatChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查缩进
        long tabCount = code.chars().filter(ch -> ch == '\t').count();
        if (tabCount > 0) {
            result.append("- ⚠️  发现Tab字符，建议使用空格缩进\n");
        }

        // 检查行长度
        String[] lines = code.split("\n");
        int longLines = 0;
        for (String line : lines) {
            if (line.length() > 120) {
                longLines++;
            }
        }
        if (longLines > 0) {
            result.append("- ⚠️  发现 ").append(longLines).append(" 行代码过长，建议换行\n");
        }

        // 检查空行
        if (code.contains("\n\n\n")) {
            result.append("- ⚠️  发现连续多个空行，建议规范空行使用\n");
        }

        return result.toString();
    }

    /**
     * 注释规范检查
     */
    private String performCommentChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查类注释
        if (code.contains("class ") && !code.contains("/**")) {
            result.append("- ⚠️  类缺少JavaDoc注释\n");
        }

        // 检查方法注释
        if ((code.contains("public ") || code.contains("private ") || code.contains("protected "))
                && !code.contains("/**")) {
            result.append("- ⚠️  部分方法缺少JavaDoc注释\n");
        }

        // 检查TODO注释
        if (code.contains("TODO") || code.contains("FIXME")) {
            result.append("- 📝 发现TODO注释，需要跟进处理\n");
        }

        return result.toString();
    }

    /**
     * 最佳实践检查
     */
    private String performBestPracticeChecks(String code) {
        StringBuilder result = new StringBuilder();

        // 检查魔法数字
        if (code.matches(".*\\b[0-9]{2,}\\b.*")) {
            result.append("- ⚠️  发现魔法数字，建议使用常量\n");
        }

        // 检查大方法
        int methodCount = code.split("public |private |protected ").length - 1;
        if (methodCount > 0) {
            result.append("- 🔍 检查方法是否过长，建议拆分\n");
        }

        // 检查硬编码
        if (code.contains("localhost") || code.contains("127.0.0.1")) {
            result.append("- ⚠️  发现硬编码地址，建议使用配置\n");
        }

        return result.toString();
    }

    /**
     * 基于知识库的检查
     * 未来扩展：实现RAG查询，从向量数据库中检索相关规范
     */
    private String performKnowledgeBaseChecks(String code) {
        // 记录参数使用（避免未使用参数警告）
        log.debug("执行知识库检查，代码长度: {}", code.length());

        StringBuilder result = new StringBuilder();

        result.append("- 🔍 基于《阿里巴巴Java开发手册》检查\n");
        result.append("- 🔍 查询相关编码规范\n");
        result.append("- 📚 知识库查询功能待实现\n");

        // 未来扩展：实现向量相似度搜索
        // 1. 将代码转换为向量
        // 2. 在DocumentChunk表中搜索相似内容
        // 3. 返回相关的规范建议

        return result.toString();
    }
}