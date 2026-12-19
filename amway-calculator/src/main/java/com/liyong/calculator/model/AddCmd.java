package com.liyong.calculator.model;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * @description: Add
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 03:01
 **/
public class AddCmd extends AbstractBinaryCmd {
    public AddCmd(BigDecimal left, BigDecimal right, MathContext mathContext) {
        super(left, right, mathContext);
    }

    @Override
    protected BigDecimal compute() {
        return left.add(right, mathContext);
    }

    @Override
    public String description() {
        return left + " + " + right;
    }
}
