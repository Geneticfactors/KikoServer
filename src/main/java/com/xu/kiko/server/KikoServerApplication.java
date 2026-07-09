package com.xu.kiko.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * KikoServer 应用入口
 * 负责启动 Spring Boot 后端服务
 */
@SpringBootApplication
public class KikoServerApplication {

    /**
     * 应用启动方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(KikoServerApplication.class, args);
    }

}
