package com.liyong.calculator.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @description: Calculate 上下文物件(可擴充)
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 02:52
 **/
public class CalcContext {
    private BigDecimal current = BigDecimal.ZERO;

    public BigDecimal getCurrent() {
        return current;
    }

    public void setCurrent(BigDecimal current) {
        this.current = Objects.requireNonNull(current);
    }

}
