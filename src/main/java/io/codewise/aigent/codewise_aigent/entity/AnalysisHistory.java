package io.codewise.aigent.codewise_aigent.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分析历史实体类
 * 存储代码分析的请求和结果
 */
@Data
@Entity
@Table(name = "analysis_history")
public class AnalysisHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String requestCode;

    /**
     * 分析报告，使用JSON格式存储结构化数据
     */
    @Column(nullable = false, columnDefinition = "JSONB")
    private String reportContent;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 构造函数 - 基本构造函数
     */
    public AnalysisHistory() {
    }

    /**
     * 构造函数 - 完整参数构造函数
     */
    public AnalysisHistory(User user, String requestCode, String reportContent) {
        this.user = user;
        this.requestCode = requestCode;
        this.reportContent = reportContent;
    }
}