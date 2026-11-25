package com.farm.product.config;

import com.farm.product.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证拦截器
 * <p>
 * 拦截所有需要认证的HTTP请求，从请求头中获取JWT令牌并进行验证。
 * 验证通过后，将用户信息（userId、username）设置到请求属性中，
 * 供后续的Controller使用。
 * </p>
 * <p>
 * 排除的路径（在WebMvcConfig中配置）：
 * - /api/auth/**  登录注册等认证接口
 * - /upload/**    上传文件的静态资源访问
 * </p>
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 请求预处理方法
     * <p>
     * 在Controller方法执行之前调用，用于验证JWT令牌的有效性。
     * 如果令牌有效，提取用户信息并放入request属性；
     * 如果令牌无效或缺失，返回401未授权状态码。
     * </p>
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @return true-放行请求；false-拦截请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行OPTIONS预检请求（CORS跨域时浏览器会先发送OPTIONS请求）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取JWT令牌
        String token = request.getHeader("Authorization");

        // 如果token为空，返回401未授权
        if (token == null || token.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // 去除Bearer前缀（前端通常以 "Bearer xxxxx" 的格式传递token）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            // 解析并验证JWT令牌
            Claims claims = JwtUtil.parseToken(token);

            // 从令牌中提取用户信息，设置到request属性中
            // 后续Controller可以通过 request.getAttribute("userId") 获取当前登录用户ID
            request.setAttribute("userId", claims.get("userId", Integer.class));
            // 后续Controller可以通过 request.getAttribute("username") 获取当前登录用户名
            request.setAttribute("username", claims.get("username", String.class));

            // 验证通过，放行请求
            return true;
        } catch (Exception e) {
            // JWT解析失败（令牌过期、签名错误等），返回401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }

}
