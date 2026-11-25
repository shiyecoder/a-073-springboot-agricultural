package com.farm.product.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * <p>
 * 用于生成和解析JSON Web Token（JWT）。
 * JWT是一种基于Token的认证机制，用户登录成功后服务端生成JWT返回给前端，
 * 前端后续每次请求都携带该Token，服务端通过验证Token确认用户身份。
 * </p>
 * <p>
 * Token中包含的信息（Claims）：
 * - userId   用户ID
 * - username 用户名
 * - roleId   角色ID
 * </p>
 */
public class JwtUtil {

    /**
     * JWT签名密钥（用于加密和验证Token）
     * 注意：生产环境中应该使用更复杂的密钥并从配置文件读取
     */
    private static final String SECRET_KEY = "REPLACED_SENSITIVE_PLACEHOLDER";

    /**
     * Token有效期：24小时（单位：毫秒）
     */
    private static final long EXPIRATION = 24 * 60 * 60 * 1000L;

    /**
     * 生成JWT令牌
     * <p>
     * 将用户信息（userId、username、roleId）封装到JWT中，
     * 设置签名算法和过期时间，生成Token字符串。
     * </p>
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param roleId   角色ID
     * @return 生成的JWT令牌字符串
     */
    public static String generateToken(Integer userId, String username, Integer roleId) {
        // 创建Claims（JWT的载荷部分），存放用户信息
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleId", roleId);

        // 构建JWT
        return Jwts.builder()
                // 设置自定义载荷数据
                .setClaims(claims)
                // 设置主题（用户名）
                .setSubject(username)
                // 设置签发时间
                .setIssuedAt(new Date())
                // 设置过期时间（当前时间 + 24小时）
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                // 设置签名算法和密钥
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                // 生成Token字符串
                .compact();
    }

    /**
     * 解析JWT令牌
     * <p>
     * 验证Token的签名和有效期，解析出其中包含的用户信息。
     * 如果Token无效（签名错误、已过期等），将抛出异常。
     * </p>
     *
     * @param token JWT令牌字符串
     * @return Claims对象，包含userId、username、roleId等信息
     * @throws io.jsonwebtoken.ExpiredJwtException   Token已过期
     * @throws io.jsonwebtoken.SignatureException     签名验证失败
     * @throws io.jsonwebtoken.MalformedJwtException  Token格式错误
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                // 设置签名密钥（与生成时使用的密钥一致）
                .setSigningKey(SECRET_KEY)
                // 解析Token并获取Claims
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证Token是否有效
     *
     * @param token JWT令牌字符串
     * @return true-有效；false-无效（过期、签名错误等）
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
