package com.geoguard.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置（CORS）。
 * 解决本地前后端分离开发时，前端（5173）请求后端（8080）被浏览器拦截的问题。
 */
@Configuration // 声明为 Spring 全局配置类，启动时自动加载
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 对所有后端接口路径生效
                // 注意：开启 allowCredentials(true) 时，Spring Boot 3 必须用 allowedOriginPatterns 而非 allowedOrigins
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // OPTIONS 为浏览器跨域预检请求
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
