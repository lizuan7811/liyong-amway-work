package com.liyong.luckydraw.amwayluckydraw.service;

import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawResultResponse;
import com.liyong.luckydraw.amwayluckydraw.controller.form.QueryEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.model.LuckyDrawDto;

import java.util.List;

/**
 * 抽獎與活動查詢服務介面，定義單抽、批次抽獎與獎品查詢契約。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:34
 */
public interface DrawApiService {

    /**
     * 執行單次抽獎（具冪等性）。
     *
     * @param luckyDrawDto 抽獎請求參數（須包含 userId、eventId 與 idempotencyKey）
     * @return 單次抽獎結果
     */
    DrawResultResponse luckyDrawOnce(LuckyDrawDto luckyDrawDto);

    /**
     * 執行批次抽獎（具冪等性）。
     *
     * @param luckyDrawDto 抽獎請求參數（須包含 userId、eventId、idempotencyKey 與 count）
     * @return 批次抽獎結果清單
     */
    List<DrawResultResponse> luckyDrawBatch(LuckyDrawDto luckyDrawDto);

    /**
     * 查詢指定活動的獎品名稱、剩餘庫存與機率（bp）。
     *
     * @param eventId 活動 ID
     * @return 活動與獎品查詢結果
     */
    QueryEventAndPrizeResponse query(Long eventId);
}