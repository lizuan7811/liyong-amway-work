package com.liyong.luckydraw.amwayluckydraw.controller;

import com.liyong.luckydraw.amwayluckydraw.controller.form.BatchDrawRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawResultResponse;
import com.liyong.luckydraw.amwayluckydraw.controller.form.EventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.service.DrawApiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 10:10
 **/
@RequestMapping("/api")
@RestController()
public class ApiController {
    private DrawApiService drawApiService;

//    REST API：POST /events/{id}/draw（單抽）、
    @PostMapping(value = "/events/{eventId}/draw")
    public ResponseEntity<DrawResultResponse> singleDraw( @PathVariable Long eventId,
                                                          @Valid @RequestBody DrawRequest request) {

        return ResponseEntity.ok().build();
    }
//    POST /events/{id}/draw/batch（多抽，帶 count）、
    @PostMapping(value = "/events/{eventId}/draw/batch")
    public ResponseEntity<List<DrawResultResponse>> batchDraw(@PathVariable("eventId") Long eventId,
                                                              @Valid @RequestBody BatchDrawRequest request) {

        return ResponseEntity.ok().build();
    }
    //    GET /api/events/{eventId}/prizes：查目前獎品、庫存、機率，USER 和 ADMIN 都能看。
    @GetMapping(value = "/events/{eventId}/prizes")
    public ResponseEntity<EventAndPrizeResponse> queryEventAndPrize(@PathVariable("eventId") Long eventId) {

        return ResponseEntity.ok().build();
    }
}