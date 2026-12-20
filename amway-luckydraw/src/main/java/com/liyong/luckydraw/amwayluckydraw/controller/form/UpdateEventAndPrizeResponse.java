package com.liyong.luckydraw.amwayluckydraw.controller.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

import java.io.Serializable;

/**
 * @author: Lizuan
 * @date: 2026/12/20
 * @time: 上午 08:55
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UpdateEventAndPrizeResponse implements Serializable {
    @JsonProperty("prizeId")
    private Long prizeId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("probabilityBp")
    private Integer probabilityBp;

    @JsonProperty("stockRemaining")
    private Integer stockRemaining;
}
