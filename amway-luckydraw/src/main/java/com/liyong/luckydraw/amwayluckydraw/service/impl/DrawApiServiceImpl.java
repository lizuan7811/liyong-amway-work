package com.liyong.luckydraw.amwayluckydraw.service.impl;

import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawResultResponse;
import com.liyong.luckydraw.amwayluckydraw.controller.form.QueryEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.database.entity.DrawRecords;
import com.liyong.luckydraw.amwayluckydraw.database.entity.EventPrizes;
import com.liyong.luckydraw.amwayluckydraw.database.entity.Events;
import com.liyong.luckydraw.amwayluckydraw.database.entity.UserEventQuotas;
import com.liyong.luckydraw.amwayluckydraw.database.projection.EventPrizeWithNameView;
import com.liyong.luckydraw.amwayluckydraw.database.repo.DrawRecordsRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.EventPrizesRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.EventsRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.UserEventQuotasRepo;
import com.liyong.luckydraw.amwayluckydraw.model.LuckyDrawDto;
import com.liyong.luckydraw.amwayluckydraw.service.DrawApiService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

/**
 * 抽獎與活動查詢服務實作：負責冪等重放、額度與庫存條件式扣減、機率抽選與抽獎紀錄持久化。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 09:34
 */
@Service
public class DrawApiServiceImpl implements DrawApiService {

    private final EventPrizesRepo eventPrizesRepo;

    private final DrawRecordsRepo drawRecordsRepo;
    private final UserEventQuotasRepo userEventQuotasRepo;
    private final EventsRepo eventsRepo;
    private final IntSupplier randomSupplier;

    /**
     * 建立抽獎服務實作並注入活動獎品、抽獎紀錄與使用者額度 Repository。
     *
     * @param eventPrizesRepo     活動獎品資料存取介面
     * @param drawRecordsRepo     抽獎紀錄資料存取介面
     * @param userEventQuotasRepo 使用者活動額度資料存取介面
     */
    @Autowired
    public DrawApiServiceImpl(EventPrizesRepo eventPrizesRepo,
                              DrawRecordsRepo drawRecordsRepo,
                              UserEventQuotasRepo userEventQuotasRepo, EventsRepo eventsRepo, IntSupplier randomSupplier) {
        this.eventPrizesRepo = eventPrizesRepo;
        this.drawRecordsRepo = drawRecordsRepo;
        this.userEventQuotasRepo = userEventQuotasRepo;
        this.eventsRepo = eventsRepo;
        this.randomSupplier = randomSupplier;
    }

    /**
     * 執行單次抽獎（具冪等性），於交易內扣除額度與庫存並回傳抽獎結果。
     *
     * @param luckyDrawDto 包含使用者 ID、活動 ID 與冪等鍵的抽獎參數
     * @return 單次抽獎結果回應
     */
    @Override
    @Transactional
    public DrawResultResponse luckyDrawOnce(LuckyDrawDto luckyDrawDto) {
        Objects.requireNonNull(luckyDrawDto, "luckyDrawDto must not be null");
        Long userId = Objects.requireNonNull(luckyDrawDto.getUserId(), "userId must not be null");
        Long eventId = Objects.requireNonNull(luckyDrawDto.getEventId(), "eventId must not be null");
        String idempotencyKey = Objects.requireNonNull(luckyDrawDto.getIdempotencyKey(), "idempotencyKey must not be null");
        return execDraw(userId, eventId, idempotencyKey, false, 1);
    }

    /**
     * 執行批次抽獎（具冪等性），依 count 逐筆抽選並回傳結果清單。
     *
     * @param luckyDrawDto 包含使用者 ID、活動 ID、冪等鍵與抽獎次數的抽獎參數
     * @return 批次抽獎結果清單
     */
    @Override
    @Transactional
    public DrawResultResponse luckyDrawBatch(LuckyDrawDto luckyDrawDto) {
        Objects.requireNonNull(luckyDrawDto, "luckyDrawDto must not be null");
        Long userId = Objects.requireNonNull(luckyDrawDto.getUserId(), "userId must not be null");
        Long eventId = Objects.requireNonNull(luckyDrawDto.getEventId(), "eventId must not be null");
        String idempotencyKey = Objects.requireNonNull(luckyDrawDto.getIdempotencyKey(), "idempotencyKey must not be null");
        Integer count = Objects.requireNonNull(luckyDrawDto.getCount(), "count must not be null");

        DrawResultResponse batchResult = execDraw(userId, eventId, idempotencyKey, true, count);
        return batchResult;
    }

    /**
     * 查詢指定活動的獎品名稱、剩餘庫存與機率（bp）。
     *
     * @param eventId 活動 ID
     * @return 活動與獎品查詢回應
     */
    @Override
    @Transactional(readOnly = true)
    public QueryEventAndPrizeResponse query(Long eventId) {
        List<EventPrizeWithNameView> eventPrizeViews = eventPrizesRepo.findAllWithPrizeNameByEventId(eventId);
        if (eventPrizeViews.isEmpty()) {
            throw new EntityNotFoundException("Data not found");
        }

        List<QueryEventAndPrizeResponse.EventAndPrizeInfo> queryEventAndPrizeResponseList = eventPrizeViews.stream()
                .map(e -> QueryEventAndPrizeResponse.EventAndPrizeInfo.builder()
                        .prizeId(e.prizeId())
                        .name(e.prizeName())
                        .probabilityBp(e.probabilityBp())
                        .stockRemaining(e.stockRemaining())
                        .build())
                .collect(Collectors.toList());

        return QueryEventAndPrizeResponse.builder()
                .eventAndPrize(queryEventAndPrizeResponseList)
                .build();
    }

    /**
     * 抽獎主流程：先查冪等紀錄重放，再驗證額度與活動設定，最後於交易內扣減與寫入紀錄。
     *
     * @param userId         使用者 ID
     * @param eventId        活動 ID
     * @param idempotencyKey 冪等鍵（批次時作為前綴）
     * @param isBatch        是否為批次抽獎
     * @param batchCount     批次抽獎次數
     * @return 抽獎結果回應
     */
    private DrawResultResponse execDraw(Long userId, Long eventId, String idempotencyKey, boolean isBatch, int batchCount) {
        int drawCount = isBatch ? batchCount : 1;

        DrawResultResponse existing = findExistingResult(userId, eventId, idempotencyKey, drawCount);
        if (existing != null) {
            return existing;
        }
        validatedEventAndRequest(userId, eventId, drawCount);

        return executeDrawInTransaction(userId, eventId, idempotencyKey, drawCount);
    }

    /**
     * 驗證抽獎次數與使用者在該活動的剩餘額度是否足夠。
     *
     * @param userId    使用者 ID
     * @param eventId   活動 ID
     * @param drawCount 本次請求抽獎次數
     */
    private void validatedEventAndRequest(Long userId, Long eventId, int drawCount) {
        if (drawCount <= 0) {
            throw new IllegalArgumentException("drawCount must be > 0");
        }

        Events event = eventsRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found: eventId=" + eventId));

        // valid if event expired
        LocalDateTime now = LocalDateTime.now();
        if (event.getStartAt() != null && now.isBefore(event.getStartAt())) {
            throw new IllegalStateException("Event has not started yet: eventId=" + eventId);
        }
        if (event.getEndAt() != null && now.isAfter(event.getEndAt())) {
            throw new IllegalStateException("Event has ended: eventId=" + eventId);
        }

        int maxDraws = Objects.requireNonNullElse(event.getMaxDrawsPerUser(), 0);
        if (maxDraws < drawCount) {
            throw new IllegalArgumentException("Quota remaining is too low");
        }

        UserEventQuotas quota = userEventQuotasRepo.findByUserIdAndEventId(userId, eventId)
                .orElseGet(() -> createInitialQuota(userId, eventId, maxDraws, now));

        int remaining = Objects.requireNonNullElse(quota.getQuotaRemaining(), 0);
        if (remaining < drawCount) {
            throw new IllegalArgumentException("Quota remaining is too low");
        }
    }

    private UserEventQuotas createInitialQuota(Long userId, Long eventId, int maxDraws, LocalDateTime now) {
        UserEventQuotas quota = UserEventQuotas.builder()
                .userId(userId)
                .eventId(eventId)
                .quotaRemaining(maxDraws)
                .createdAt(now)
                .updatedAt(now)
                .build();
        try {
            return userEventQuotasRepo.saveAndFlush(quota);
        } catch (DataIntegrityViolationException ex) {
            // 併發第一次抽時，另一條交易可能已先插好 (user_id, event_id)
            return userEventQuotasRepo.findByUserIdAndEventId(userId, eventId)
                    .orElseThrow(() -> ex);
        }
    }

    /**
     * 依冪等鍵或前綴查詢既有抽獎紀錄；若已存在則直接組裝重放結果。
     *
     * @param userId         使用者 ID
     * @param eventId        活動 ID
     * @param idempotencyKey 冪等鍵或批次前綴
     * @param drawCount      請求抽獎次數
     * @return 既有抽獎結果；查無紀錄時回傳 {@code null}
     */
    private DrawResultResponse findExistingResult(Long userId, Long eventId, String idempotencyKey, int drawCount) {
        List<DrawRecords> drawRecords = drawRecordsRepo.findBatchByIdempotencyPrefix(userId, eventId, idempotencyKey);
        if (drawRecords == null || drawRecords.isEmpty()) {
            return null;
        }
        List<DrawResultResponse.DrawResultItem> drawResultItems = drawRecords.stream()
                .map(draw -> new DrawResultResponse.DrawResultItem(
                        draw.getId(),
                        draw.getResultType(),
                        draw.getPrizeId(),
                        draw.getIdempotencyKey()
                ))
                .toList();
        return DrawResultResponse.builder()
                .eventId(eventId)
                .userId(userId)
                .batchIdempotencyKey(idempotencyKey)
                .requestedCount(drawCount)
                .resultItemList(drawResultItems)
                .build();
    }

    /**
     * 執行原子扣額度、逐次機率抽選、條件式扣庫存（不足降級為 NO_PRIZE）並批次寫入抽獎紀錄。
     *
     * @param userId         使用者 ID
     * @param eventId        活動 ID
     * @param idempotencyKey 冪等鍵（批次時加上 {@code #i} 後綴）
     * @param drawCount      抽獎次數
     * @return 本次抽獎結果回應
     */
    private DrawResultResponse executeDrawInTransaction(Long userId, Long eventId, String idempotencyKey, int drawCount) {
        int updatedQuotas = userEventQuotasRepo.decrementQuotaIfEnough(userId, eventId, drawCount);
        if (updatedQuotas == 0) {
            throw new IllegalStateException("Insufficient quota for userId=" + userId + ", eventId=" + eventId);
        }

        List<EventPrizes> orderedPrizes = eventPrizesRepo.findAllByEventIdOrderByIdAsc(eventId);

        List<DrawRecords> recordsToSave = new ArrayList<>(drawCount);
        List<DrawResultResponse.DrawResultItem> items = new ArrayList<>(drawCount);

        for (int i = 1; i <= drawCount; i++) {
            Long hitPrizedId = rollPrize(orderedPrizes);
            String resultType = "NO_PRIZE";
            Long finalPrizeId = null;

            if (hitPrizedId != null) {
                int updatedStockRows = eventPrizesRepo.decrementStockIfAvailable(eventId, hitPrizedId);
                if (updatedStockRows == 1) {
                    resultType = "WIN";
                    finalPrizeId = hitPrizedId;
                }
            }
            String itemKey = (drawCount == 1) ? idempotencyKey : idempotencyKey + "#" + i;

            LocalDateTime now = LocalDateTime.now();

            DrawRecords record = DrawRecords.builder()
                    .userId(userId)
                    .eventId(eventId)
                    .prizeId(finalPrizeId)
                    .drawIndex((long) i)
                    .resultType(resultType)
                    .idempotencyKey(itemKey)
                    .createdAt(now)
                    .build();

            recordsToSave.add(record);

            items.add(new DrawResultResponse.DrawResultItem(
                    (long) i,
                    resultType,
                    finalPrizeId,
                    itemKey
            ));
        }
        drawRecordsRepo.saveAll(recordsToSave);

        return DrawResultResponse.builder()
                .eventId(eventId)
                .userId(userId)
                .batchIdempotencyKey(idempotencyKey)
                .requestedCount(drawCount)
                .resultItemList(items)
                .build();
    }

    /**
     * 以 0～9999 均勻隨機數配合獎品基點（bp）累加區間進行抽選；未命中任何區間則回傳 {@code null}（銘謝惠顧）。
     *
     * @param orderedPrizes 固定排序的活動獎品清單
     * @return 中獎獎品 ID；銘謝惠顧時回傳 {@code null}
     */
    private Long rollPrize(List<EventPrizes> orderedPrizes) {
        int randNum = randomSupplier.getAsInt(); // 0 ~ 9999
        int cumulative = 0;

        for (EventPrizes prize : orderedPrizes) {
            int bp = Objects.requireNonNullElse(prize.getProbabilityBp(), 0);
            if (bp <= 0) {
                continue;
            }
            cumulative += bp;
            if (randNum < cumulative) {
                return prize.getPrizeId();
            }
        }

        return null; // 落在 10000 - sum(bp) 的銘謝惠顧區間
    }
}