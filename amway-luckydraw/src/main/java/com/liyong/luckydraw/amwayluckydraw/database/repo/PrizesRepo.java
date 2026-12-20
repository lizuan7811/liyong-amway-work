package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Prizes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 獎品主檔資料存取介面，負責獎品基本資料的 CRUD 與查詢。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:32
 */
@Repository
public interface PrizesRepo extends JpaRepository<Prizes, Long> {
}