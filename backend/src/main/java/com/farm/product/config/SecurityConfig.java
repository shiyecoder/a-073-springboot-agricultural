package com.farm.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置类
 * 仅用于提供 BCryptPasswordEncoder 密码加密器
 * 禁用 Security 的默认登录和权限控制，由自定义 JWT 拦截器处理
 */
@Configuration
public class SecurityConfig {

    /**
     * 注册 BCrypt 密码加密器到 Spring 容器
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 关闭 Spring Security 默认的安全策略，允许所有请求通过
     * 项目使用自定义 JWT 拦截器进行认证
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .authorizeRequests()
                .anyRequest().permitAll();
        return http.build();
    }
}
