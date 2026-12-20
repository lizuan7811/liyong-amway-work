package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.DrawRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 抽獎紀錄資料存取介面，負責抽獎明細持久化與冪等重放查詢。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:30
 */
@Repository
public interface DrawRecordsRepo extends JpaRepository<DrawRecords, Long> {

    /**
     * 依使用者、活動與冪等鍵（含批次 {@code #i} 前綴）查詢既有抽獎紀錄，供冪等重放使用。
     *
     * @param userId         使用者主鍵 ID
     * @param eventId        活動主鍵 ID
     * @param idempotencyKey 單抽冪等鍵或批次前綴
     * @return 依主鍵升冪排序的抽獎紀錄清單
     */
    @Query("""
            SELECT dr
            FROM DrawRecords dr
            WHERE dr.userId = :userId
              AND dr.eventId = :eventId
              AND (
                    dr.idempotencyKey = :key
                 OR dr.idempotencyKey LIKE CONCAT(:key, '#%')
              )
            ORDER BY dr.id ASC
            """)
    List<DrawRecords> findBatchByIdempotencyPrefix(
            @Param("userId") Long userId,
            @Param("eventId") Long eventId,
            @Param("key") String idempotencyKey
    );
}