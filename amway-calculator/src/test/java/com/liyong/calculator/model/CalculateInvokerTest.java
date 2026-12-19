package com.liyong.calculator.model;

import com.liyong.calculator.factory.CmdFactory;
import com.liyong.calculator.service.CalculateInvoker;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CalculateInvokerTest {

    @Test
    void lifoUndoAndRedoSequence() {
        CalculateInvoker invoker = new CalculateInvoker();

        BigDecimal r1 = invoker.execute(CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("5")));   // 15
        BigDecimal r2 = invoker.execute(CmdFactory.create(new BigDecimal("20"), "*", new BigDecimal("2")));   // 40
        BigDecimal r3 = invoker.execute(CmdFactory.create(new BigDecimal("100"), "-", new BigDecimal("1")));  // 99

        assertEquals(0, r1.compareTo(new BigDecimal("15")));
        assertEquals(0, r2.compareTo(new BigDecimal("40")));
        assertEquals(0, r3.compareTo(new BigDecimal("99")));

        assertEquals(0, invoker.undo().orElseThrow().compareTo(new BigDecimal("40")));
        assertEquals(0, invoker.undo().orElseThrow().compareTo(new BigDecimal("15")));
        assertEquals(0, invoker.undo().orElseThrow().compareTo(new BigDecimal("0")));
        assertEquals(Optional.empty(), invoker.undo());

        assertEquals(0, invoker.redo().orElseThrow().compareTo(new BigDecimal("15")));
        assertEquals(0, invoker.redo().orElseThrow().compareTo(new BigDecimal("40")));
        assertEquals(0, invoker.redo().orElseThrow().compareTo(new BigDecimal("99")));
        assertEquals(Optional.empty(), invoker.redo());
    }

    @Test
    void executeAfterUndoShouldClearRedoStack() {
        CalculateInvoker invoker = new CalculateInvoker();

        invoker.execute(CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("5"))); // 15
        invoker.execute(CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("10"))); // 20

        assertEquals(0, invoker.undo().orElseThrow().compareTo(new BigDecimal("15")));

        // 分叉：新運算後不該還能 redo 出 20
        invoker.execute(CmdFactory.create(new BigDecimal("1"), "+", new BigDecimal("1"))); // 2
        assertEquals(Optional.empty(), invoker.redo());
    }

    @Test
    void failedExecuteShouldNotPushUndoOrClearRedo() {
        CalculateInvoker invoker = new CalculateInvoker();

        invoker.execute(CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("5"))); // 15
        invoker.undo(); // redo 有 15

        assertThrows(
                ArithmeticException.class,
                () -> invoker.execute(CmdFactory.create(new BigDecimal("10"), "/", BigDecimal.ZERO))
        );

        assertEquals(0, invoker.redo().orElseThrow().compareTo(new BigDecimal("15")));
    }

    @Test
    void clearShouldResetStateAndHistory() {
        CalculateInvoker invoker = new CalculateInvoker();

        invoker.execute(CmdFactory.create(new BigDecimal("10"), "+", new BigDecimal("5")));
        BigDecimal cleared = invoker.clear();

        assertEquals(0, cleared.compareTo(BigDecimal.ZERO));
        assertEquals(Optional.empty(), invoker.undo());
        assertEquals(Optional.empty(), invoker.redo());
    }
}