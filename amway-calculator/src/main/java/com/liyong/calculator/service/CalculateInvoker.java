package com.liyong.calculator.service;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import com.liyong.calculator.model.CalcContext;
import com.liyong.calculator.model.Command;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 02:14
 **/
public class CalculateInvoker {
    private final CalcContext calcContext = new CalcContext();

    private final Deque<Command> redoDeque = new ArrayDeque<>();

    private final Deque<Command> undoDeque = new ArrayDeque<>();

    public BigDecimal execute(Command command) {
        BigDecimal result = command.execute(calcContext);
        undoDeque.push(command);
        redoDeque.clear();
        return result;
    }

    public Optional<BigDecimal> undo() {
        if (undoDeque.isEmpty()) return Optional.empty();
        Command cmd = undoDeque.pop();
        BigDecimal restore = cmd.undo(calcContext);
        redoDeque.push(cmd);
        return Optional.of(restore);
    }

   public Optional<BigDecimal> redo() {
        if (redoDeque.isEmpty()) return Optional.empty();
        Command cmd = redoDeque.pop();
        BigDecimal result = cmd.execute(calcContext);
        undoDeque.push(cmd);
        return Optional.of(result);
    }

    public BigDecimal clear(){
        calcContext.setCurrent(BigDecimal.ZERO);
        undoDeque.clear();
        redoDeque.clear();
        return calcContext.getCurrent();
    }

    public BigDecimal current(){
        return calcContext.getCurrent();
    }
}