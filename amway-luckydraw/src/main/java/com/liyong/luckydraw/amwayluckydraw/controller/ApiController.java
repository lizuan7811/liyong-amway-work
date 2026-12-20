package com.liyong.luckydraw.amwayluckydraw.controller;

import com.liyong.luckydraw.amwayluckydraw.controller.form.BatchDrawRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawResultResponse;
import com.liyong.luckydraw.amwayluckydraw.controller.form.QueryEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.model.JwtPrincipal;
import com.liyong.luckydraw.amwayluckydraw.model.LuckyDrawDto;
import com.liyong.luckydraw.amwayluckydraw.service.DrawApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 抽獎與活動查詢 API
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 10:10
 **/
@Tag(name = "Lucky Draw API", description = "單抽、批次抽獎與活動獎品查詢")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api")
@RestController
@Validated
public class ApiController {

    private final DrawApiService drawApiService;

    @Autowired
    public ApiController(DrawApiService drawApiService) {
        this.drawApiService = drawApiService;
    }

    @Operation(
            summary = "單抽",
            description = "依冪等鍵執行單次抽獎並扣除額度與庫存"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "抽獎成功",
                    content = @Content(schema = @Schema(implementation = DrawResultResponse.class))),
            @ApiResponse(responseCode = "400", description = "參數驗證失敗", content = @Content),
            @ApiResponse(responseCode = "401", description = "未登入或 Token 無效", content = @Content),
            @ApiResponse(responseCode = "409", description = "額度不足或冪等衝突", content = @Content)
    })
    @PostMapping(value = "/events/{eventId}/draw")
    public ResponseEntity<DrawResultResponse> singleDraw(
            @Parameter(description = "活動 ID（須 >= 1）", example = "1")
            @PathVariable @Min(value = 1, message = "eventId 必須大於 0") Long eventId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal JwtPrincipal principal,
            @Validated @RequestBody DrawRequest request) {
        DrawResultResponse response = drawApiService.luckyDrawOnce(LuckyDrawDto.builder()
                .userId(principal.userId())
                .eventId(eventId)
                .idempotencyKey(request.getIdempotencyKey())
                .build());
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "批次抽獎",
            description = "依 count 執行多次抽獎，支援冪等前綴（idempotencyKey#i）"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "抽獎成功",
                    content = @Content(schema = @Schema(implementation = DrawResultResponse.class))),
            @ApiResponse(responseCode = "400", description = "參數驗證失敗", content = @Content),
            @ApiResponse(responseCode = "401", description = "未登入或 Token 無效", content = @Content),
            @ApiResponse(responseCode = "409", description = "額度不足或冪等衝突", content = @Content)
    })
    @PostMapping(value = "/events/{eventId}/draw/batch")
    public ResponseEntity<List<DrawResultResponse>> batchDraw(
            @Parameter(description = "活動 ID（須 >= 1）", example = "1")
            @PathVariable("eventId") @Min(value = 1, message = "eventId 必須大於 0") Long eventId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal JwtPrincipal principal,
            @Validated @RequestBody BatchDrawRequest request) {
        List<DrawResultResponse> results = drawApiService.luckyDrawBatch(LuckyDrawDto.builder()
                .userId(principal.userId())
                .eventId(eventId)
                .idempotencyKey(request.getIdempotencyKey())
                .count(request.getCount())
                .build());
        return ResponseEntity.ok(results);
    }

    @Operation(
            summary = "查詢活動與獎品設定",
            description = "查詢目前獎品、總庫存、剩餘庫存與機率（bp），USER 與 ADMIN 皆可存取"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查詢成功",
                    content = @Content(schema = @Schema(implementation = QueryEventAndPrizeResponse.class))),
            @ApiResponse(responseCode = "400", description = "參數驗證失敗", content = @Content),
            @ApiResponse(responseCode = "401", description = "未登入或 Token 無效", content = @Content),
            @ApiResponse(responseCode = "404", description = "查無活動", content = @Content)
    })
    @GetMapping(value = "/events/{eventId}/prizes")
    public ResponseEntity<QueryEventAndPrizeResponse> queryEventAndPrize(
            @Parameter(description = "活動 ID（須 >= 1）", example = "1")
            @PathVariable("eventId") @Min(value = 1, message = "eventId 必須大於 0") Long eventId) {
        QueryEventAndPrizeResponse response = drawApiService.query(eventId);
        return ResponseEntity.ok(response);
    }
}