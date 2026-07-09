package com.rise.news;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.rise.news.mapper")
@EnableAsync
public class RiseNewsBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(RiseNewsBackApplication.class, args);
    }
}
