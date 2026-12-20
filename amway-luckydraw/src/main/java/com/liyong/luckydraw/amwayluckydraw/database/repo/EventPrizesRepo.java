package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.EventPrizes;
import com.liyong.luckydraw.amwayluckydraw.database.projection.EventPrizeWithNameView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

/**
 * 活動獎品資料存取介面，負責獎品設定查詢、悲觀鎖定與條件式庫存扣減。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:32
 */
@Repository
public interface EventPrizesRepo extends JpaRepository<EventPrizes, Long> {

    /**
     * 以悲觀寫入鎖（{@code PESSIMISTIC_WRITE}）查詢指定活動的所有獎品設定，供後台調整庫存與機率時防併發。
     *
     * @param eventId 活動主鍵 ID
     * @return 依主鍵升冪排序的活動獎品清單
     */
    @Lock(PESSIMISTIC_WRITE)
    @Query("SELECT ep FROM EventPrizes ep WHERE ep.eventId = :eventId ORDER BY ep.id ASC")
    List<EventPrizes> findAllByEventIdForUpdate(@Param("eventId") Long eventId);

    /**
     * 查詢指定活動的獎品清單並聯結獎品名稱投影，供前台與管理端檢視。
     *
     * @param eventId 活動主鍵 ID
     * @return 包含獎品名稱、庫存與機率的投影清單
     */
    @Query("""
            SELECT new com.liyong.luckydraw.amwayluckydraw.database.projection.EventPrizeWithNameView(
                ep.id,
                ep.eventId,
                ep.prizeId,
                p.name,
                ep.stockTotal,
                ep.stockRemaining,
                ep.probabilityBp
            )
            FROM EventPrizes ep
            JOIN ep.prize p
            WHERE ep.eventId = :eventId
            ORDER BY ep.id ASC
            """)
    List<EventPrizeWithNameView> findAllWithPrizeNameByEventId(@Param("eventId") Long eventId);

    /**
     * 依活動 ID 查詢獎品設定並固定以主鍵升冪排序，供抽選區間計算使用。
     *
     * @param eventId 活動主鍵 ID
     * @return 固定排序的活動獎品清單
     */
    List<EventPrizes> findAllByEventIdOrderByIdAsc(Long eventId);

    /**
     * 於剩餘庫存大於 0 的條件下原子扣減 1 份庫存並更新時間戳記。
     *
     * @param eventId 活動主鍵 ID
     * @param prizeId 獎品主鍵 ID
     * @return 實際更新的資料列數（1 表示扣減成功，0 表示無庫存或不存在）
     */
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE EventPrizes ep
        SET ep.stockRemaining = ep.stockRemaining - 1,
            ep.updatedAt = CURRENT_TIMESTAMP
        WHERE ep.eventId = :eventId
          AND ep.prizeId = :prizeId
          AND ep.stockRemaining > 0
        """)
    int decrementStockIfAvailable(
            @Param("eventId") Long eventId,
            @Param("prizeId") Long prizeId
    );
}