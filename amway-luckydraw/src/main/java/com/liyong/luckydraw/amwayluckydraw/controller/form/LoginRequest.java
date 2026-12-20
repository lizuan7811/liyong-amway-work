package com.liyong.luckydraw.amwayluckydraw.controller.form;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 11:15
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest implements Serializable {

    @NotNull(message = "userNmae 不可為空")
    private String userNmae;

    @NotNull(message = "password 不可為空")
    private String paswd;
}
