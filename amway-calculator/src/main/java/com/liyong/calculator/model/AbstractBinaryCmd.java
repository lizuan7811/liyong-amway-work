package com.liyong.calculator.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

/**
 * 二元運算指令的抽象基底類別，封裝運算元、精度設定與撤銷所需的狀態快照。
 *
 * <p>每次執行 {@link #execute(CalcContext)} 時會先記錄執行前的
 * {@code current} 值於 {@link #previousValue}，再委派子類別實作
 * {@link #compute()} 計算結果並回寫狀態；{@link #undo(CalcContext)}
 * 則將狀態還原為 {@link #previousValue}。
 */
public abstract class AbstractBinaryCmd implements Command {
    protected final BigDecimal left;
    protected final BigDecimal right;
    protected final MathContext mathContext;
    protected BigDecimal previousValue;

    protected AbstractBinaryCmd(BigDecimal left, BigDecimal right, MathContext mathContext) {
        this.left = Objects.requireNonNull(left, "left must not be null");
        this.right = Objects.requireNonNull(right, "right must not be null");
        this.mathContext = Objects.requireNonNull(mathContext, "mathContext must not be null");
    }

    /**
     * 執行具體的二元數值運算。
     *
     * @return 計算結果
     */
    protected abstract BigDecimal compute();

    @Override
    public BigDecimal execute(CalcContext state) {
        Objects.requireNonNull(state, "state must not be null");
        BigDecimal prev = state.getCurrent();
        BigDecimal result = compute();
        this.previousValue = prev;
        state.setCurrent(result);
        return result;
    }

    @Override
    public BigDecimal undo(CalcContext state) {
        Objects.requireNonNull(state, "state must not be null");
        if (previousValue == null) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        state.setCurrent(previousValue);
        return previousValue;
    }
}