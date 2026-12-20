package com.liyong.luckydraw.amwayluckydraw.database.repo;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 使用者資料存取介面，負責帳號查詢與基本 CRUD 操作。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:31
 */
@Repository
public interface UsersRepo extends JpaRepository<Users, Long> {

    /**
     * 依登入帳號查詢使用者紀錄，供認證與角色載入使用。
     *
     * @param username 登入帳號
     * @return 對應的使用者實體；不存在時回傳 {@link Optional#empty()}
     */
    Optional<Users> findByUsername(String username);
}