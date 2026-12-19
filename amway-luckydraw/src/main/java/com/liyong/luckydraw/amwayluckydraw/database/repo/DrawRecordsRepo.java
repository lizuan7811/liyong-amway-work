package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.DrawRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 09:30
 **/
@Repository
public interface DrawRecordsRepo extends JpaRepository<DrawRecords, Long> {
}
