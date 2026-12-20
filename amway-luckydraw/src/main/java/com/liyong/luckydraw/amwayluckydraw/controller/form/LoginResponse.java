package com.liyong.luckydraw.amwayluckydraw.controller.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Lizuan
 * @date: 2026/12/20
 * @time: 下午 07:07
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    String bearer;

    String token;

    long ttlSeconds;
}
