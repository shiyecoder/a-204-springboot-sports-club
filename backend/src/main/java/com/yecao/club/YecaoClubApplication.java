package com.yecao.club;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 野草体育俱乐部管理平台启动类
 */
@SpringBootApplication
@MapperScan("com.yecao.club.mapper")
public class YecaoClubApplication {
    public static void main(String[] args) {
        SpringApplication.run(YecaoClubApplication.class, args);
    }
}
