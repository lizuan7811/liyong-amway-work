package com.liyong.calculator.model;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * @description: Divide
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 03:03
 **/
public class DivideCmd extends AbstractBinaryCmd {
    private static final int DIV_SCALE = 10;

    public DivideCmd(BigDecimal left, BigDecimal right, MathContext mathContext) {
        super(left, right, mathContext);
    }

    @Override
    protected BigDecimal compute() {
        if (right.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Divide by zero");
        }
        return left.divide(right, DIV_SCALE, mathContext.getRoundingMode());
    }

    @Override
    public String description() {
        return left + " / " + right;
    }
}
