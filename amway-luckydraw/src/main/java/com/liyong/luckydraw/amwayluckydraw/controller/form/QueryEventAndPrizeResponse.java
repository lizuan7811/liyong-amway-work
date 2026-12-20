package com.liyong.luckydraw.amwayluckydraw.controller.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 10:03
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class QueryEventAndPrizeResponse implements Serializable {

    @JsonProperty(value = "eventAndPrizes")
    private List<EventAndPrizeInfo> eventAndPrize;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @SuperBuilder
    public static class EventAndPrizeInfo implements Serializable {
        @JsonProperty("prizeId")
        private Long prizeId;

        @JsonProperty("name")
        private String name;

        @JsonProperty("probabilityBp")
        private Integer probabilityBp;

        @JsonProperty("stockRemaining")
        private Integer stockRemaining;
    }
}