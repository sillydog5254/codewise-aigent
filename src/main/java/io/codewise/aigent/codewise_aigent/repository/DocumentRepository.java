package io.codewise.aigent.codewise_aigent.repository;

import io.codewise.aigent.codewise_aigent.entity.Document;
import io.codewise.aigent.codewise_aigent.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 文档数据访问层
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /**
     * 根据用户查找文档列表
     * 
     * @param user 用户
     * @return 文档列表
     */
    List<Document> findByUser(User user);

    /**
     * 根据用户ID查找文档列表
     * 
     * @param userId 用户ID
     * @return 文档列表
     */
    List<Document> findByUserId(Long userId);

    /**
     * 根据文件名查找文档
     * 
     * @param fileName 文件名
     * @param user     用户
     * @return 文档对象
     */
    Document findByFileNameAndUser(String fileName, User user);

    /**
     * 统计用户的文档数量
     * 
     * @param userId 用户ID
     * @return 文档数量
     */
    long countByUserId(Long userId);

    /**
     * 查找用户处理中的文档
     * 
     * @param userId 用户ID
     * @return 处理中的文档列表
     */
    @Query("SELECT d FROM Document d WHERE d.user.id = :userId AND d.status = 'PROCESSING'")
    List<Document> findProcessingDocumentsByUserId(@Param("userId") Long userId);
}