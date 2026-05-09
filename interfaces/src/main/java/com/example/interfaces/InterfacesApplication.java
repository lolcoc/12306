package com.example.interfaces;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 接口层启动类
 * <p>
 * 负责提供 RESTful API 接口，处理 HTTP 请求和响应
 * 扫描范围：interfaces、application、infrastructure 层
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.example.interfaces",
        "com.example.application",
        "com.example.infrastructure"
})
@MapperScan("com.example.infrastructure.*.mapper")
@EnableScheduling  // 启用定时任务
public class InterfacesApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterfacesApplication.class, args);
    }

}
