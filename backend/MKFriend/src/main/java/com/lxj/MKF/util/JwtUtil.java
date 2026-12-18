package com.lxj.MKF.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    // 从配置文件读取密钥（yml里面配置 jwt.secret）
    @Value("${jwt.secret}")
    private String secret;

    // 过期时间 30分钟，单位秒
    private static final long EXPIRE_SECOND = 86400;

    /**
     * 获取加密密钥
     */
    private SecretKey getSecretKey() {
        // 密钥长度至少32位，HS256要求
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT token
     * @param userId 用户id
     * @return jwt字符串
     */
    public String createToken(Long userId) {
        Map<String,Object> claims = new HashMap<>();
        claims.put("userId", userId);

        long now = System.currentTimeMillis();
        Date expireDate = new Date(now + EXPIRE_SECOND * 1000L);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(expireDate)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析token，拿到载荷
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从token中获取userId
     */
    public Long getUserIdByToken(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.get("userId").toString());
    }

    /**
     * 校验token是否合法、是否过期
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            // token过期
        } catch (MalformedJwtException e) {
            // token格式错误
        } catch (SignatureException e) {
            // 签名错误，密钥不对
        } catch (IllegalArgumentException e) {
            // token为空
        }
        return false;
    }
}
