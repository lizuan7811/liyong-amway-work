package com.liyong.luckydraw.amwayluckydraw.controller.form;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 11:12
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrawResultResponse implements Serializable {
    private Long eventId;
    private Long userId;
    private String batchIdempotencyKey;
    private int requestedCount;
    private List<DrawResultItem> resultItemList;

    public record DrawResultItem(
            Long drawIndex,
            String resultType,
            Long prizedId,
            String idempotencyKey
    ) implements Serializable {
    }
}