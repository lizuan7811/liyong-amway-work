package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Events;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 抽獎活動資料存取介面，負責活動主檔的 CRUD 與基本查詢。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:32
 */
@Repository
public interface EventsRepo extends JpaRepository<Events, Long> {
}