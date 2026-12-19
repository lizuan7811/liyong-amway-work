package com.liyong.calculator.model;

import com.liyong.calculator.parser.ExpressionParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ExpressionParserTest {

    @Test
    void parseFullBinaryExpression() {
        var expr = ExpressionParser.parse("  123 + 134 ");
        assertEquals(new BigDecimal("123"), expr.left());
        assertEquals("+", expr.operator());
        assertEquals(new BigDecimal("134"), expr.right());
    }

    @Test
    void parseNegativeNumbers() {
        var expr = ExpressionParser.parse("-12.5 * -2.5");
        assertEquals(new BigDecimal("-12.5"), expr.left());
        assertEquals("*", expr.operator());
        assertEquals(new BigDecimal("-2.5"), expr.right());
    }

    @Test
    void parseImplicitLeftOperand() {
        var expr = ExpressionParser.parse("+123");
        assertNull(expr.left());
        assertEquals("+", expr.operator());
        assertEquals(new BigDecimal("123"), expr.right());
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = {"", "   ", "123", "123+", "abc+1", "123/0/2", "123..4+1"})
    void parseInvalidInputsShouldThrow(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse(invalid));
    }

    @Test
    void parseNullShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse(null));
    }
}