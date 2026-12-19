package com.liyong.calculator.model;

import com.liyong.calculator.factory.CmdFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class BinaryCmdAndFactoryTest {

    @Test
    void addSubtractMultiplyDivideWithPrecision() {
        CalcContext state = new CalcContext();

        BigDecimal addRes = CmdFactory.create(new BigDecimal("123"), "+", new BigDecimal("134")).execute(state);
        assertEquals(0, addRes.compareTo(new BigDecimal("257")));
        assertEquals(0, state.getCurrent().compareTo(new BigDecimal("257")));

        BigDecimal subRes = CmdFactory.create(new BigDecimal("-10"), "-", new BigDecimal("5")).execute(state);
        assertEquals(0, subRes.compareTo(new BigDecimal("-15")));

        BigDecimal mulRes = CmdFactory.create(new BigDecimal("-2.5"), "*", new BigDecimal("4")).execute(state);
        assertEquals(0, mulRes.compareTo(new BigDecimal("-10.0")));

        BigDecimal divRes = CmdFactory.create(new BigDecimal("10"), "/", new BigDecimal("3")).execute(state);
        assertEquals(new BigDecimal("3.3333333333"), divRes);
        assertEquals(
                new BigDecimal("3.333333"),
                divRes.setScale(6, RoundingMode.HALF_UP)
        );
    }

    @Test
    void divideByZeroShouldThrowAndNotMutateState() {
        CalcContext state = new CalcContext();
        state.setCurrent(new BigDecimal("42"));

        Command divZero = CmdFactory.create(new BigDecimal("10"), "/", BigDecimal.ZERO);
        assertThrows(ArithmeticException.class, () -> divZero.execute(state));
        assertEquals(0, state.getCurrent().compareTo(new BigDecimal("42")));
    }

    @Test
    void undoShouldRestorePreviousState() {
        CalcContext state = new CalcContext();
        state.setCurrent(new BigDecimal("100"));

        Command cmd = CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("5"));
        cmd.execute(state);
        assertEquals(0, state.getCurrent().compareTo(new BigDecimal("15")));

        cmd.undo(state);
        assertEquals(0, state.getCurrent().compareTo(new BigDecimal("100")));
    }
}