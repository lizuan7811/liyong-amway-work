package com.liyong.calculator.constant;

/**
 * @description: 指令執行類型
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 02:28
 **/

public enum CalcType {
    REDO("/redo"),
    UNDO("/undo"),
    CLEAR("/clear"),
    EXIT("/exit"),
    EXECUTE("");

    private final String value;

    CalcType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
