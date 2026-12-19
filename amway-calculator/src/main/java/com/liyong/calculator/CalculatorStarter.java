package com.liyong.calculator;

import com.liyong.calculator.model.Command;
import com.liyong.calculator.constant.CalcType;
import com.liyong.calculator.factory.CmdFactory;
import com.liyong.calculator.parser.ExpressionParser;
import com.liyong.calculator.service.CalculateInvoker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class CalculatorStarter {

    public static void main(String[] args) {
        CalculateInvoker invoker = new CalculateInvoker();
        IO.println("Calculator ready. Enter expression (e.g. 123+134, +123) or /undo, /redo, /clear, /exit.");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String input;
            while ((input = br.readLine()) != null) {
                if (input.isBlank()) {
                    continue;
                }
                if (!execCmd(invoker, input)) {
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean execCmd(CalculateInvoker invoker, String input) {
        CalcType calcType = processCmdType(input);

        try {
            return switch (calcType) {
                case UNDO -> {
                    System.out.println(invoker.undo()
                            .map(v -> v.setScale(6, RoundingMode.HALF_UP).toPlainString())
                            .orElse("Nothing to undo"));
                    yield true;
                }
                case REDO -> {
                    System.out.println(invoker.redo()
                            .map(v -> v.setScale(6, RoundingMode.HALF_UP).toPlainString())
                            .orElse("Nothing to redo"));
                    yield true;
                }
                case CLEAR -> {
                    System.out.println(invoker.clear().setScale(6, RoundingMode.HALF_UP).toPlainString());
                    yield true;
                }
                case EXECUTE -> {
                    ExpressionParser.ParsedExpression expr = ExpressionParser.parse(input);
                    BigDecimal effectiveLeft = (expr.left() != null)
                            ? expr.left()
                            : invoker.current(); // 沒有寫左邊就接上一次結果（初始為 0）

                    Command command = CmdFactory.create(effectiveLeft, expr.operator(), expr.right());
                    BigDecimal result = invoker.execute(command);
                    System.out.println(result.setScale(6, RoundingMode.HALF_UP).toPlainString());
                    yield true;
                }
                case EXIT -> {
                    System.out.println("Bye!");
                    yield false;
                }
            };
        } catch (IllegalArgumentException | ArithmeticException e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        }
    }

    private static CalcType processCmdType(String input) {
        String normalized = input.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals(CalcType.REDO.value())) {
            return CalcType.REDO;
        } else if (normalized.equals(CalcType.UNDO.value())) {
            return CalcType.UNDO;
        } else if (normalized.equals(CalcType.CLEAR.value())) {
            return CalcType.CLEAR;
        } else if (normalized.equals(CalcType.EXIT.value())) {
            return CalcType.EXIT;
        }
        return CalcType.EXECUTE;
    }
}