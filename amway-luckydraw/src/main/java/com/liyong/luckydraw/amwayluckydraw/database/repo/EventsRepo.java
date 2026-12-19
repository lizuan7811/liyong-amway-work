package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Events;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 09:32
 **/

@Repository
public interface EventsRepo extends JpaRepository<Events, Long> {
}
