package com.liyong.luckydraw.amwayluckydraw;

import com.liyong.luckydraw.amwayluckydraw.controller.form.DrawResultResponse;
import com.liyong.luckydraw.amwayluckydraw.database.entity.DrawRecords;
import com.liyong.luckydraw.amwayluckydraw.database.entity.EventPrizes;
import com.liyong.luckydraw.amwayluckydraw.database.entity.Events;
import com.liyong.luckydraw.amwayluckydraw.database.entity.UserEventQuotas;
import com.liyong.luckydraw.amwayluckydraw.database.repo.DrawRecordsRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.EventPrizesRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.EventsRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.UserEventQuotasRepo;
import com.liyong.luckydraw.amwayluckydraw.model.LuckyDrawDto;
import com.liyong.luckydraw.amwayluckydraw.service.impl.DrawApiServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DrawApiServiceImpl 單元測試：機率區間邊界、庫存抽完降級、次數上限、冪等重送。
 * 隨機數以 IntSupplier 注入固定值，獎品機率固定為一獎 100bp、二獎 500bp、三獎 1000bp，
 * 累加區間為 [0,100) 一獎、[100,600) 二獎、[600,1600) 三獎、[1600,10000) 銘謝惠顧。
 */
@ExtendWith(MockitoExtension.class)
class DrawApiServiceImplTest {

    @Mock EventPrizesRepo eventPrizesRepo;
    @Mock DrawRecordsRepo drawRecordsRepo;
    @Mock UserEventQuotasRepo userEventQuotasRepo;
    @Mock EventsRepo eventsRepo;

    // 注入固定隨機數建立 Service，確保抽獎區間與邊界行為可重現
    private DrawApiServiceImpl serviceWithRandom(int fixedRand) {
        IntSupplier randomSupplier = () -> fixedRand;
        return new DrawApiServiceImpl(eventPrizesRepo, drawRecordsRepo,
                userEventQuotasRepo, eventsRepo, randomSupplier);
    }

    // 建立預設抽獎請求 DTO（userId=1, eventId=1, idempotencyKey="test-key"）
    private LuckyDrawDto dto(int count) {
        return LuckyDrawDto.builder()
                .userId(1L).eventId(1L)
                .idempotencyKey("test-key").count(count)
                .build();
    }

    // 建立預設庫存 10 的獎品設定，用於模擬活動獎池
    private EventPrizes prize(long prizeId, int probabilityBp) {
        EventPrizes ep = new EventPrizes();
        ep.setEventId(1L);
        ep.setPrizeId(prizeId);
        ep.setProbabilityBp(probabilityBp);
        ep.setStockRemaining(10);
        return ep;
    }

    /**
     * 走完一次正常單抽的 mock 前置：無冪等紀錄、活動存在、quota 足夠並扣減成功。
     * stockRows 為 null 時不 stub 庫存扣減（銘謝惠顧路徑不會呼叫它，stub 了會被 strict stubs 判未使用）。
     */
    private DrawResultResponse drawOnce(int fixedRand, Long expectedHitPrizeId, Integer stockRows) {
        Events event = new Events();
        event.setId(1L);
        event.setMaxDrawsPerUser(10);
        UserEventQuotas quota = UserEventQuotas.builder()
                .userId(1L).eventId(1L).quotaRemaining(10).build();

        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        when(eventsRepo.findById(1L)).thenReturn(Optional.of(event));
        when(userEventQuotasRepo.findByUserIdAndEventId(1L, 1L))
                .thenReturn(Optional.of(quota));
        when(userEventQuotasRepo.decrementQuotaIfEnough(1L, 1L, 1)).thenReturn(1);
        when(eventPrizesRepo.findAllByEventIdOrderByIdAsc(1L))
                .thenReturn(List.of(prize(1L, 100), prize(2L, 500), prize(3L, 1000)));
        if (stockRows != null) {
            when(eventPrizesRepo.decrementStockIfAvailable(1L, expectedHitPrizeId))
                    .thenReturn(stockRows);
        }
        return serviceWithRandom(fixedRand).luckyDrawOnce(dto(1));
    }

    // 隨機數 99 落在 [0,100) 一獎區間上界，應中獎且扣減一獎庫存
    @Test
    void rand99_winsFirstPrize() {
        var result = drawOnce(99, 1L, 1);
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(1L, result.getResultItemList().get(0).prizedId());
    }

    // 隨機數 100 落在 [100,600) 二獎區間下界，應中獎且扣減二獎庫存
    @Test
    void rand100_winsSecondPrize() {
        var result = drawOnce(100, 2L, 1);
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(2L, result.getResultItemList().get(0).prizedId());
    }

    // 隨機數 1599 落在 [600,1600) 三獎區間上界，應中獎且扣減三獎庫存
    @Test
    void rand1599_winsThirdPrize() {
        var result = drawOnce(1599, 3L, 1);
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(3L, result.getResultItemList().get(0).prizedId());
    }

    // 隨機數 1600 落在 [1600,10000) 未中獎區間，應回傳 NO_PRIZE 且不呼叫庫存扣減
    @Test
    void rand1600_noPrizeAndNoStockDeduct() {
        var result = drawOnce(1600, null, null);
        assertEquals("NO_PRIZE", result.getResultItemList().get(0).resultType());
        assertNull(result.getResultItemList().get(0).prizedId());
        verify(eventPrizesRepo, never()).decrementStockIfAvailable(anyLong(), anyLong());
    }

    // 命中一獎但條件更新回 0（庫存已被搶完），應降級為銘謝惠顧避免超抽
    @Test
    void hitButStockExhausted_downgradesToNoPrize() {
        // 命中一獎區間，但條件更新回 0 列（庫存已被抽完）→ 降級銘謝惠顧，不超抽
        var result = drawOnce(50, 1L, 0);
        assertEquals("NO_PRIZE", result.getResultItemList().get(0).resultType());
        assertNull(result.getResultItemList().get(0).prizedId());
    }

    // 批次抽獎傳入 count=0 屬非法參數，應拋出 IllegalArgumentException
    @Test
    void batchCountZero_throws() {
        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        assertThrows(IllegalArgumentException.class,
                () -> serviceWithRandom(0).luckyDrawBatch(dto(0)));
    }

    // 活動不存在時應拋出 EntityNotFoundException
    @Test
    void eventNotFound_throws() {
        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        when(eventsRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> serviceWithRandom(0).luckyDrawOnce(dto(1)));
    }

    // 單人抽獎上限為 0 時應拒絕抽獎，且不得扣減獎品庫存
    @Test
    void quotaLimitZero_throwsAndDoesNotDraw() {
        Events event = new Events();
        event.setId(1L);
        event.setMaxDrawsPerUser(0); // 上限 0，第一次抽就該被擋
        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        when(eventsRepo.findById(1L)).thenReturn(Optional.of(event));
        assertThrows(IllegalArgumentException.class,
                () -> serviceWithRandom(0).luckyDrawOnce(dto(1)));
        verify(eventPrizesRepo, never()).decrementStockIfAvailable(anyLong(), anyLong());
    }

    // 相同 idempotencyKey 重送時直接回傳既有紀錄，不重複扣 quota 與庫存
    @Test
    void idempotentReplay_returnsExistingWithoutDeducting() {
        DrawRecords existing = new DrawRecords();
        existing.setUserId(1L);
        existing.setEventId(1L);
        existing.setIdempotencyKey("test-key");
        existing.setResultType("NO_PRIZE");
        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of(existing));

        var result = serviceWithRandom(0).luckyDrawOnce(dto(1));

        assertEquals(1, result.getResultItemList().size());
        assertEquals("NO_PRIZE", result.getResultItemList().get(0).resultType());
        verify(userEventQuotasRepo, never()).decrementQuotaIfEnough(anyLong(), anyLong(), anyInt());
        verify(eventPrizesRepo, never()).decrementStockIfAvailable(anyLong(), anyLong());
    }

    // 查詢不存在的活動（無獎品設定）時應拋出 EntityNotFoundException
    @Test
    void queryEventNotFound_throws() {
        when(eventPrizesRepo.findAllWithPrizeNameByEventId(99L)).thenReturn(List.of());
        assertThrows(EntityNotFoundException.class, () -> serviceWithRandom(0).query(99L));
    }

    // 隨機數 599 落在 [100,600) 二獎區間上界，應中獎且扣減二獎庫存
    @Test
    void rand599_winsSecondPrize() {
        var result = drawOnce(599, 2L, 1);
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(2L, result.getResultItemList().get(0).prizedId());
    }

    // 隨機數 600 落在 [600,1600) 三獎區間下界，應中獎且扣減三獎庫存
    @Test
    void rand600_winsThirdPrize() {
        var result = drawOnce(600, 3L, 1);
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(3L, result.getResultItemList().get(0).prizedId());
    }

    // quota 條件扣減回 0（併發搶光）時應拋出例外，且不得扣減獎品庫存
    @Test
    void quotaDecrementReturnsZero_throwsAndDoesNotDeductStock() {
        Events event = new Events();
        event.setId(1L);
        event.setMaxDrawsPerUser(10);
        UserEventQuotas quota = UserEventQuotas.builder()
                .userId(1L).eventId(1L).quotaRemaining(1).build();

        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        when(eventsRepo.findById(1L)).thenReturn(Optional.of(event));
        when(userEventQuotasRepo.findByUserIdAndEventId(1L, 1L))
                .thenReturn(Optional.of(quota));
        // 模擬併發競態：查詢當下還有 1 次，但條件更新被別的請求搶先扣完而回傳 0
        when(userEventQuotasRepo.decrementQuotaIfEnough(1L, 1L, 1)).thenReturn(0);

        assertThrows(IllegalArgumentException.class,
                () -> serviceWithRandom(0).luckyDrawOnce(dto(1)));
        verify(eventPrizesRepo, never()).decrementStockIfAvailable(anyLong(), anyLong());
    }

    // 批次抽獎 2 次皆命中一獎：第 1 筆中獎、第 2 筆因庫存耗盡降級為 NO_PRIZE
    @Test
    void batchDraw_twoDrawsBothHitFirstPrize() {
        Events event = new Events();
        event.setId(1L);
        event.setMaxDrawsPerUser(10);
        UserEventQuotas quota = UserEventQuotas.builder()
                .userId(1L).eventId(1L).quotaRemaining(10).build();

        when(drawRecordsRepo.findBatchByIdempotencyPrefix(1L, 1L, "test-key"))
                .thenReturn(List.of());
        when(eventsRepo.findById(1L)).thenReturn(Optional.of(event));
        when(userEventQuotasRepo.findByUserIdAndEventId(1L, 1L))
                .thenReturn(Optional.of(quota));
        when(userEventQuotasRepo.decrementQuotaIfEnough(1L, 1L, 2)).thenReturn(1);
        when(eventPrizesRepo.findAllByEventIdOrderByIdAsc(1L))
                .thenReturn(List.of(prize(1L, 100), prize(2L, 500), prize(3L, 1000)));
        // 第一次有庫存扣減成功，第二次已被搶完降級為銘謝惠顧
        when(eventPrizesRepo.decrementStockIfAvailable(1L, 1L)).thenReturn(1, 0);

        DrawResultResponse result = serviceWithRandom(50).luckyDrawBatch(dto(2));

        assertEquals(2, result.getResultItemList().size());
        assertEquals("WIN", result.getResultItemList().get(0).resultType());
        assertEquals(1L, result.getResultItemList().get(0).prizedId());
        assertEquals("NO_PRIZE", result.getResultItemList().get(1).resultType());
        assertNull(result.getResultItemList().get(1).prizedId());
    }

}
