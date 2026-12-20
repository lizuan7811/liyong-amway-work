package com.liyong.luckydraw.amwayluckydraw.service.impl;

import com.liyong.luckydraw.amwayluckydraw.controller.form.UpdateEventAndPrizeResponse;
import com.liyong.luckydraw.amwayluckydraw.database.entity.EventPrizes;
import com.liyong.luckydraw.amwayluckydraw.database.entity.Prizes;
import com.liyong.luckydraw.amwayluckydraw.database.repo.EventPrizesRepo;
import com.liyong.luckydraw.amwayluckydraw.database.repo.PrizesRepo;
import com.liyong.luckydraw.amwayluckydraw.model.UpdateEveAndPri;
import com.liyong.luckydraw.amwayluckydraw.service.DrawManagerService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 活動獎項設定更新服務實作
 *
 * @author Lizuan
 * @date 2026/12/19
 */
@Service
public class DrawManagerServiceImpl implements DrawManagerService {

    private static final int MAX_PROBABILITY_BP = 10_000;

    private final EventPrizesRepo eventPrizesRepo;
    private final PrizesRepo prizesRepo;

    @Autowired
    public DrawManagerServiceImpl(EventPrizesRepo eventPrizesRepo, PrizesRepo prizesRepo) {
        this.eventPrizesRepo = eventPrizesRepo;
        this.prizesRepo = prizesRepo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateEventAndPrizeResponse updateEventsAndPrize(UpdateEveAndPri request) {
        Objects.requireNonNull(request, "UpdateEveAndPri must not be null");
        Long eventId = Objects.requireNonNull(request.getEventId(), "eventId must not be null");
        Long prizeId = Objects.requireNonNull(request.getPrizeId(), "prizeId must not be null");
        int newTotal = Objects.requireNonNull(request.getStockTotal(), "stockTotal must not be null");
        int newProbabilityBp = Objects.requireNonNull(request.getProbabilityBp(), "probabilityBp must not be null");

        if (newTotal < 0) {
            throw new IllegalArgumentException("stockTotal must be >= 0");
        }
        if (newProbabilityBp < 0 || newProbabilityBp > MAX_PROBABILITY_BP) {
            throw new IllegalArgumentException("probabilityBp must be between 0 and " + MAX_PROBABILITY_BP);
        }

        // 鎖定同活動所有獎項列，避免併發修改造成總機率超標或庫存覆蓋
        List<EventPrizes> eventPrizeList = eventPrizesRepo.findAllByEventIdForUpdate(eventId);
        if (eventPrizeList.isEmpty()) {
            throw new EntityNotFoundException("No event prize group found for eventId=" + eventId);
        }

        EventPrizes target = eventPrizeList.stream()
                .filter(item -> prizeId.equals(item.getPrizeId()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Event prize not found for eventId=" + eventId + ", prizeId=" + prizeId));

        int currentTotal = Objects.requireNonNullElse(target.getStockTotal(), 0);
        int currentRemaining = Objects.requireNonNullElse(target.getStockRemaining(), 0);
        int alreadyDrawn = Math.max(0, currentTotal - currentRemaining);

        if (newTotal < alreadyDrawn) {
            throw new IllegalArgumentException(
                    "stockTotal (" + newTotal + ") must be >= already drawn (" + alreadyDrawn + ")");
        }

        int othersProbabilityBp = eventPrizeList.stream()
                .filter(item -> !prizeId.equals(item.getPrizeId()))
                .mapToInt(item -> Objects.requireNonNullElse(item.getProbabilityBp(), 0))
                .sum();

        long totalProbabilityBp = (long) othersProbabilityBp + newProbabilityBp;
        if (totalProbabilityBp > MAX_PROBABILITY_BP) {
            throw new IllegalArgumentException(
                    "Total probabilityBp (" + totalProbabilityBp + ") exceeds " + MAX_PROBABILITY_BP);
        }

        target.setStockTotal(newTotal);
        target.setStockRemaining(newTotal - alreadyDrawn);
        target.setProbabilityBp(newProbabilityBp);
        target.setUpdatedAt(LocalDateTime.now());

        EventPrizes saved = eventPrizesRepo.save(target);

        Prizes prize = prizesRepo.findById(saved.getPrizeId())
                .orElseThrow(() -> new EntityNotFoundException("Prize not found for id=" + saved.getPrizeId()));

        return UpdateEventAndPrizeResponse.builder()
                .prizeId(saved.getPrizeId())
                .name(prize.getName())
                .probabilityBp(saved.getProbabilityBp())
                .stockRemaining(saved.getStockRemaining())
                .build();
    }
}