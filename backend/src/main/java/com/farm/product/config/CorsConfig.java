package com.farm.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 * <p>
 * 由于前端（Vue）和后端（SpringBoot）运行在不同端口上，
 * 浏览器的同源策略会阻止跨域请求，因此需要配置CORS允许前端访问后端接口。
 * 前端运行在 localhost:5179 端口。
 * </p>
 */
@Configuration
public class CorsConfig {

    /**
     * 创建CORS过滤器Bean
     * 配置允许的来源、请求头、请求方法等跨域参数
     *
     * @return CorsFilter 跨域过滤器
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 允许的前端来源地址（Vue开发服务器地址）
        config.addAllowedOrigin("http://localhost:5179");

        // 允许携带Cookie和认证信息
        config.setAllowCredentials(true);

        // 允许所有请求头
        config.addAllowedHeader("*");

        // 允许所有HTTP请求方法（GET、POST、PUT、DELETE等）
        config.addAllowedMethod("*");

        // 暴露响应头，允许前端读取自定义响应头
        config.addExposedHeader("*");

        // 注册CORS配置，对所有路径生效
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }

}
