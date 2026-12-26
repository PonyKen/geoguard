package com.geoguard;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 后端唯一启动入口（相当于前端 Vue 的 main.ts）。
 * 必须放在最顶层根包 com.geoguard 下，才能扫描到所有子包中的配置和接口。
 */
@SpringBootApplication              // Spring Boot 总开关：扫描组件、加载配置、启动内置 Tomcat(8080)
@MapperScan("com.geoguard.module")  // 扫描该包下所有 MyBatis Mapper 接口，自动生成查库代理对象
public class GeoGuardApplication {
    // Java 程序固定启动入口，点火启动整个 Spring 容器
    public static void main(String[] args) {
        SpringApplication.run(GeoGuardApplication.class, args);
    }
}
