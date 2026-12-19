package com.liyong.luckydraw.amwayluckydraw.controller.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.io.Serializable;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 09:52
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventAndPrizeRequest implements Serializable {
    @JsonProperty("probabilityBp")
    @NotNull
    @Min(0)
    @Max(10000)
    private Integer probabilityBp;

    @JsonProperty("stockTotal")
    @NotNull(message = "stockTotal 不可為空")
    @Min(value = 0, message = "stockTotal 不可小於 0")
    @Max(value = 2147483647, message = "stockTotal 超出 INT 上限")
    private Integer stockTotal;
}
