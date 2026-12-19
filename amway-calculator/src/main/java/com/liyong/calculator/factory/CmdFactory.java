package com.liyong.calculator.factory;

import com.liyong.calculator.model.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

/**
 * 二元運算指令工廠，依據運算子將左右運算元與預設精度組裝為對應的 {@link Command}。
 *
 * <p>採用宣告式註冊表（{@link #REGISTRY}）管理四則運算指令，新增運算子時只需
 * 在此註冊對應的建立函式，無需修改呼叫端流程。
 */
public final class CmdFactory {
    private static final MathContext DEFAULT_MC = new MathContext(34, RoundingMode.HALF_UP);

    @FunctionalInterface
    private interface BinaryCmdCreator {
        Command create(BigDecimal left, BigDecimal right, MathContext mc);
    }

    private static final Map<String, BinaryCmdCreator> REGISTRY = Map.of(
            "+", AddCmd::new,
            "-", SubtractCmd::new,
            "*", MultiplyCmd::new,
            "/", DivideCmd::new
    );

    private CmdFactory() {
    }

    /**
     * 建立二元運算指令。
     *
     * @param left     左運算元（不可為 {@code null}；若為隱式累積值，應先由呼叫端補齊）
     * @param operator 運算子（支援 {@code +}、{@code -}、{@code *}、{@code /}）
     * @param right    右運算元（不可為 {@code null}）
     * @return 對應的 {@link Command} 實例
     * @throws NullPointerException     當 {@code left} 或 {@code right} 為 {@code null} 時
     * @throws IllegalArgumentException 當 {@code operator} 不在支援清單內時
     */
    public static Command create(BigDecimal left, String operator, BigDecimal right) {
        Objects.requireNonNull(left, "left must not be null");
        Objects.requireNonNull(right, "right must not be null");

        BinaryCmdCreator creator = REGISTRY.get(operator);
        if (creator == null) {
            throw new IllegalArgumentException("Unknown operator: " + operator);
        }
        return creator.create(left, right, DEFAULT_MC);
    }
}