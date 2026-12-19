package com.liyong.luckydraw.amwayluckydraw.controller.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 10:03
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventAndPrizeResponse implements Serializable {
    @JsonProperty("prizeId")
    private Long prizeId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("probabilityBp")
    private Integer probabilityBp;

    @JsonProperty("stockRemaining")
    private Integer stockRemaining;
}