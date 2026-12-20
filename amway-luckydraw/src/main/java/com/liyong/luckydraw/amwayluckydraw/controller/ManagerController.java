package com.liyong.luckydraw.amwayluckydraw.controller;

import com.liyong.luckydraw.amwayluckydraw.controller.form.UpdateEventAndPrizeRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.UpdateEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.model.UpdateEveAndPri;
import com.liyong.luckydraw.amwayluckydraw.service.DrawManagerService;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @description: 活動與獎品管理 API（ADMIN）
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 09:40
 **/
@Tag(name = "Manager API", description = "活動獎品庫存與機率設定（需 ADMIN 權限）")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/manager")
@RestController
@Validated
public class ManagerController {

    private final DrawManagerService drawManagerService;

    @Autowired
    public ManagerController(DrawManagerService drawManagerService) {
        this.drawManagerService = drawManagerService;
    }

    @Operation(
            summary = "更新活動獎品庫存與機率",
            description = "機率總和（含銘謝惠顧）須 <= 10000（bp），且總庫存不可小於已抽出數量（stock_total - stock_remaining）"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功",
                    content = @Content(schema = @Schema(implementation = UpdateEventAndPrizeResponse.class))),
            @ApiResponse(responseCode = "400", description = "參數驗證失敗或違反庫存/機率規則", content = @Content),
            @ApiResponse(responseCode = "401", description = "未登入或 Token 無效", content = @Content),
            @ApiResponse(responseCode = "403", description = "權限不足（需 ROLE_ADMIN）", content = @Content),
            @ApiResponse(responseCode = "404", description = "查無活動或獎品", content = @Content)
    })
    @PutMapping("/events/{eventId}/prizes/{prizeId}")
    public ResponseEntity<UpdateEventAndPrizeResponse> updateEventAndPrize(
            @Parameter(description = "活動 ID（須 >= 1）", example = "1")
            @PathVariable @Min(value = 1, message = "eventId 必須大於 0") Long eventId,
            @Parameter(description = "獎品 ID（須 >= 1）", example = "1")
            @PathVariable @Min(value = 1, message = "prizeId 必須大於 0") Long prizeId,
            @Validated @RequestBody UpdateEventAndPrizeRequest request) throws Exception {

        UpdateEventAndPrizeResponse updateEventAndPrizeResponse = drawManagerService.updateEventsAndPrize(
                UpdateEveAndPri.builder()
                        .eventId(eventId)
                        .prizeId(prizeId)
                        .probabilityBp(request.getProbabilityBp())
                        .stockTotal(request.getStockTotal())
                        .build()
        );
        return ResponseEntity.ok().body(updateEventAndPrizeResponse);
    }
}