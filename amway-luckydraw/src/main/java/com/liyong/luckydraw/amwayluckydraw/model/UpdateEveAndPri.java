package com.liyong.luckydraw.amwayluckydraw.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

/**
 * 活動獎品更新資料傳輸物件，封裝後台調整指定獎品機率與總庫存的參數。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 上午 09:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UpdateEveAndPri {

    /** 活動主鍵 ID */
    private Long eventId;

    /** 獎品主鍵 ID */
    private Long prizeId;

    /** 獎品機率基點（bp，1 bp = 0.01%） */
    private Integer probabilityBp;

    /** 目標總庫存數量（不得小於已抽出數量） */
    private Integer stockTotal;
}