package com.xinxiang.market;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@MapperScan("com.xinxiang.market.mapper")
@SpringBootApplication
public class HometownMarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(HometownMarketApplication.class, args);
    }
}
