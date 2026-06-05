package com.hanfu;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hanfu.mapper")
public class HanfuApplication {
    public static void main(String[] args) {
        SpringApplication.run(HanfuApplication.class, args);
    }
} 