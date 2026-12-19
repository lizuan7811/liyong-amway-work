package com.liyong.calculator.model;

import java.math.BigDecimal;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 02:09
 **/
public interface Command {
    BigDecimal execute(CalcContext state);

    BigDecimal undo(CalcContext state);

    String description();
}
