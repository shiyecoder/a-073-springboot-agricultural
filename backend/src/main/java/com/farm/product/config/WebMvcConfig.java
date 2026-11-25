package com.farm.product.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Web MVC 配置类
 * <p>
 * 配置静态资源映射和JWT拦截器。
 * 静态资源映射：将URL路径 /upload/** 映射到服务器磁盘上的文件上传目录，
 * 使前端可以通过URL直接访问上传的文件（如商品图片）。
 * JWT拦截器：拦截需要认证的请求，验证用户登录状态。
 * </p>
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 从配置文件读取文件上传路径
     */
    @Value("${farm.upload-path}")
    private String uploadPath;

    /**
     * 注入JWT拦截器
     */
    @Resource
    private JwtInterceptor jwtInterceptor;

    /**
     * 配置静态资源映射
     * <p>
     * 将 /upload/** 的URL请求映射到磁盘的上传目录，
     * 这样前端可以通过 http://localhost:8085/upload/xxx.jpg 访问上传的文件
     * </p>
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件的访问路径到实际磁盘目录
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
    }

    /**
     * 注册拦截器
     * <p>
     * 添加JWT认证拦截器，拦截所有请求（/**），
     * 排除不需要认证的路径（登录注册接口、上传文件访问路径）
     * </p>
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有请求
                .addPathPatterns("/**")
                // 排除认证相关接口（登录、注册等）
                .excludePathPatterns("/api/auth/**")
                // 排除上传文件的访问路径
                .excludePathPatterns("/upload/**");
    }

}
