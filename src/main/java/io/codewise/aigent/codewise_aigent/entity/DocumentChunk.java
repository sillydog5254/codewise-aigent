package io.codewise.aigent.codewise_aigent.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 文档分块实体类
 * 存储文档分块后的文本和向量嵌入
 */
@Data
@Entity
@Table(name = "document_chunks")
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String chunkText;

    /**
     * 向量嵌入，使用pgvector扩展
     * 维度根据使用的嵌入模型确定，通常是1536（OpenAI text-embedding-ada-002）
     */
    @Column(nullable = false, columnDefinition = "vector(1536)")
    private String embedding;

    /**
     * 元数据，用于存储额外的分块信息
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    /**
     * 构造函数 - 用于创建新的文档分块
     */
    public DocumentChunk() {
    }

    /**
     * 构造函数 - 用于创建带有向量的文档分块
     */
    public DocumentChunk(Document document, String chunkText, String embedding) {
        this.document = document;
        this.chunkText = chunkText;
        this.embedding = embedding;
    }

    /**
     * 构造函数 - 包含元数据的完整构造函数
     */
    public DocumentChunk(Document document, String chunkText, String embedding, String metadata) {
        this.document = document;
        this.chunkText = chunkText;
        this.embedding = embedding;
        this.metadata = metadata;
    }
}