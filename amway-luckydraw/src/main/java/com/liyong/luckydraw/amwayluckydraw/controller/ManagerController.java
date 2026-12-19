package com.liyong.luckydraw.amwayluckydraw.controller;

import com.liyong.luckydraw.amwayluckydraw.controller.form.EventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.controller.form.UpdateEventAndPrizeRequest;
import com.liyong.luckydraw.amwayluckydraw.service.DrawManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 09:40
 **/
@RequestMapping("/api/manager")
@RestController
public class ManagerController {
    private final DrawManagerService drawManagerService;

    @Autowired
    public ManagerController(DrawManagerService drawManagerService) {
        this.drawManagerService = drawManagerService;
    }

    //    PUT /api/admin/events/{eventId}/prizes/{prizeId}：改某獎品的庫存與機率。
    //    驗證：機率總和（含銘謝惠顧）必須 <= 10000、庫存不能小於已抽出數量（stock_total - stock_remaining）。
    @PutMapping("/events/{eventId}/prizes/{prizeId}")
    public ResponseEntity<EventAndPrizeResponse> updateEventAndPrize(
            @PathVariable Long eventId,
            @PathVariable Long prizeId,
            @Validated @RequestBody UpdateEventAndPrizeRequest request) {
        return ResponseEntity.ok().build();
    }

}
