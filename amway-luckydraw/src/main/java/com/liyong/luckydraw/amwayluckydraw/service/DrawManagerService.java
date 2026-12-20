package com.liyong.luckydraw.amwayluckydraw.service;

import com.liyong.luckydraw.amwayluckydraw.controller.form.UpdateEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.model.UpdateEveAndPri;

/**
 * 抽獎活動與獎品管理服務介面，定義後台調整庫存與機率設定的契約。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:37
 */
public interface DrawManagerService {

    /**
     * 更新指定活動獎品的總庫存與機率（bp），並驗證機率總和上限與已抽出庫存限制。
     *
     * @param updateEveAndPri 活動 ID、獎品 ID、目標總庫存與機率（bp）設定
     * @return 更新後的活動獎品設定回應
     * @throws Exception 違反業務驗證規則或資料存取異常時拋出
     */
    UpdateEventAndPrizeResponse updateEventsAndPrize(UpdateEveAndPri updateEveAndPri) throws Exception;
}