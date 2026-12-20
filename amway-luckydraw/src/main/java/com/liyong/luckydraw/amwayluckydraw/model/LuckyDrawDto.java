package com.liyong.luckydraw.amwayluckydraw.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

/**
 * 抽獎請求資料傳輸物件，封裝單抽與批次抽獎所需的身分、活動、冪等與次數參數。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 04:44
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class LuckyDrawDto {

    /** 使用者主鍵 ID */
    private Long userId;

    /** 活動主鍵 ID */
    private Long eventId;

    /** 冪等鍵（單抽為完整鍵，批次抽獎作為 {@code #i} 項目鍵前綴） */
    private String idempotencyKey;

    /** 批次抽獎次數（單抽可為 {@code null} 或 1） */
    private Integer count;
}