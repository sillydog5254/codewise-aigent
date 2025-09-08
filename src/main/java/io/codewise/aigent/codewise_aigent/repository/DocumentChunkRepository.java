package io.codewise.aigent.codewise_aigent.repository;

import io.codewise.aigent.codewise_aigent.entity.Document;
import io.codewise.aigent.codewise_aigent.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 文档分块数据访问层
 * 支持向量相似度搜索
 */
@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    /**
     * 根据文档查找分块列表
     * 
     * @param document 文档
     * @return 分块列表
     */
    List<DocumentChunk> findByDocument(Document document);

    /**
     * 根据文档ID查找分块列表
     * 
     * @param documentId 文档ID
     * @return 分块列表
     */
    List<DocumentChunk> findByDocumentId(Long documentId);

    /**
     * 向量相似度搜索
     * 使用pgvector的余弦相似度计算
     * 
     * @param embedding 查询向量
     * @param limit     返回结果数量
     * @return 相似度最高的分块列表
     */
    @Query(value = """
            SELECT * FROM document_chunks
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<DocumentChunk> findSimilarChunks(
            @Param("embedding") String embedding,
            @Param("limit") int limit);

    /**
     * 在特定文档中进行向量搜索
     * 
     * @param documentId 文档ID
     * @param embedding  查询向量
     * @param limit      返回结果数量
     * @return 相似度最高的分块列表
     */
    @Query(value = """
            SELECT * FROM document_chunks
            WHERE document_id = :documentId
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<DocumentChunk> findSimilarChunksInDocument(
            @Param("documentId") Long documentId,
            @Param("embedding") String embedding,
            @Param("limit") int limit);

    /**
     * 统计文档的分块数量
     * 
     * @param documentId 文档ID
     * @return 分块数量
     */
    long countByDocumentId(Long documentId);

    /**
     * 删除文档的所有分块
     * 
     * @param documentId 文档ID
     */
    void deleteByDocumentId(Long documentId);
}