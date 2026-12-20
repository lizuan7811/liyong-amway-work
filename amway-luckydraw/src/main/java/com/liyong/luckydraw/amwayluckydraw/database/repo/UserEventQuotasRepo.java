package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.UserEventQuotas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 使用者活動抽獎額度資料存取介面，負責額度查詢與條件式原子扣減。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:32
 */
@Repository
public interface UserEventQuotasRepo extends JpaRepository<UserEventQuotas, Long> {

    /**
     * 依使用者與活動查詢抽獎額度紀錄。
     *
     * @param userId  使用者主鍵 ID
     * @param eventId 活動主鍵 ID
     * @return 對應的額度紀錄；不存在時回傳 {@link Optional#empty()}
     */
    Optional<UserEventQuotas> findByUserIdAndEventId(Long userId, Long eventId);

    /**
     * 於剩餘額度足夠的條件下原子扣減指定抽獎次數並更新時間戳記。
     *
     * @param userId    使用者主鍵 ID
     * @param eventId   活動主鍵 ID
     * @param drawCount 本次扣減的抽獎次數
     * @return 實際更新的資料列數（1 表示扣減成功，0 表示額度不足或紀錄不存在）
     */
    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE UserEventQuotas q
            SET q.quotaRemaining = q.quotaRemaining - :drawCount,
                q.updatedAt = CURRENT_TIMESTAMP
            WHERE q.userId = :userId
              AND q.eventId = :eventId
              AND q.quotaRemaining >= :drawCount
            """)
    int decrementQuotaIfEnough(
            @Param("userId") Long userId,
            @Param("eventId") Long eventId,
            @Param("drawCount") int drawCount
    );
}