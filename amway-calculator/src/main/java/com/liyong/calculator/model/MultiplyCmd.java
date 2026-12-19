package com.liyong.calculator.model;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * @description: Multiply
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 03:02
 **/
public class MultiplyCmd extends AbstractBinaryCmd {
    public MultiplyCmd(BigDecimal left, BigDecimal right, MathContext mathContext) {
        super(left, right, mathContext);
    }

    @Override
    protected BigDecimal compute() {
        return left.multiply(right, mathContext);
    }

    @Override
    public String description() {
        return left + " * " + right;
    }
}
