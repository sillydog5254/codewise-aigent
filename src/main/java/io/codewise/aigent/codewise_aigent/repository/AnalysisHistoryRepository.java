package io.codewise.aigent.codewise_aigent.repository;

import io.codewise.aigent.codewise_aigent.entity.AnalysisHistory;
import io.codewise.aigent.codewise_aigent.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分析历史数据访问层
 */
@Repository
public interface AnalysisHistoryRepository extends JpaRepository<AnalysisHistory, Long> {

    /**
     * 根据用户查找分析历史
     * 
     * @param user 用户
     * @return 分析历史列表
     */
    List<AnalysisHistory> findByUser(User user);

    /**
     * 根据用户ID查找分析历史
     * 
     * @param userId 用户ID
     * @return 分析历史列表
     */
    List<AnalysisHistory> findByUserId(Long userId);

    /**
     * 根据用户查找最近的分析历史
     * 
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近的分析历史列表
     */
    @Query("SELECT a FROM AnalysisHistory a WHERE a.user.id = :userId ORDER BY a.createdAt DESC")
    List<AnalysisHistory> findRecentByUserId(@Param("userId") Long userId);

    /**
     * 查找时间范围内的分析历史
     * 
     * @param userId    用户ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 分析历史列表
     */
    List<AnalysisHistory> findByUserIdAndCreatedAtBetween(
            Long userId,
            LocalDateTime startTime,
            LocalDateTime endTime);

    /**
     * 统计用户的分析次数
     * 
     * @param userId 用户ID
     * @return 分析次数
     */
    long countByUserId(Long userId);

    /**
     * 删除用户的所有分析历史
     * 
     * @param userId 用户ID
     */
    void deleteByUserId(Long userId);
}