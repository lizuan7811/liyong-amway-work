package com.liyong.luckydraw.amwayluckydraw.controller.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 11:15
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchDrawRequest {

    @JsonProperty("idempotencyKey")
    @NotNull(message = "idempotencyKey 不可為空")
    private String idempotencyKey;

    @JsonProperty("count")
    @NotNull(message = "count 不可為空")
    @Min(value = 0, message = "count 不可小於 0")
    @Max(value = 2147483647, message = "count 超出 INT 上限")
    private Integer count;
}
