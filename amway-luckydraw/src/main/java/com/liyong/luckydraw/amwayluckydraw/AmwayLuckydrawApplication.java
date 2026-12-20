package com.liyong.luckydraw.amwayluckydraw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 抽獎系統 Spring Boot 應用程式進入點，負責元件掃描、自動組態與內嵌容器啟動。
 */
@SpringBootApplication
public class AmwayLuckydrawApplication {

    /**
     * 啟動應用程式上下文。
     *
     * @param args 命令列啟動參數
     */
    public static void main(String[] args) {
        SpringApplication.run(AmwayLuckydrawApplication.class, args);
    }
}