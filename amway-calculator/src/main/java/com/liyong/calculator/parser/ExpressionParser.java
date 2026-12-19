package com.liyong.calculator.parser;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 算式字串解析器，負責將輸入的二元運算式拆解為 {@link ParsedExpression}。
 *
 * <p>支援完整格式（{@code left op right}）與省略左運算元的連續運算格式
 * （{@code op right}，此時 {@link ParsedExpression#left()} 為 {@code null}，
 * 由呼叫端決定是否沿用目前累積值）。支援正負號與小數，不符合格式時拋出
 * {@link IllegalArgumentException}。
 *
 * @author Lizuan
 * @date 2026/12/19
 * @time 下午 03:55
 */
public final class ExpressionParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^\\s*([+-]?\\d+(?:\\.\\d+)?)?\\s*([+\\-*/])\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*$"
    );

    /**
     * 解析後的算式結構。
     *
     * @param left     左運算元；省略時為 {@code null}
     * @param operator 運算子（{@code +}、{@code -}、{@code *}、{@code /}）
     * @param right    右運算元
     */
    public record ParsedExpression(BigDecimal left, String operator, BigDecimal right) {
    }

    /**
     * 解析算式字串。
     *
     * @param input 使用者輸入的算式字串
     * @return 解析後的 {@link ParsedExpression}
     * @throws IllegalArgumentException 當輸入為 {@code null}、空字串或格式不符時
     */
    public static ParsedExpression parse(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Invalid expression");
        }
        Matcher matcher = PATTERN.matcher(input);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid format: " + input);
        }
        String leftStr = matcher.group(1);
        BigDecimal left = (leftStr == null) ? null : new BigDecimal(leftStr);
        String operator = matcher.group(2);
        String rightStr = matcher.group(3);
        BigDecimal right = new BigDecimal(rightStr);

        return new ParsedExpression(left, operator, right);
    }
}