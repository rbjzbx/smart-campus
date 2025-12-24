package io.sxw.auth.security;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.json.JSONObject;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.RegisteredPayload;
import io.sxw.auth.constant.Constant;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {
    /**
     * 盐值很重要，不能泄漏，且每个项目都应该不一样，可以放到配置文件中
     */
    private static final String KEY = "spring-ai-api";

    // Token类型常量
    private static final String TOKEN_TYPE_ACCESS = "access_token";
    private static final String TOKEN_TYPE_REFRESH = "refresh_token";
    private static final String TOKEN_TYPE = "token_type";

    // Token过期时间配置（单位：小时）
    private static final int ACCESS_TOKEN_EXPIRE_HOURS = 48; // 访问令牌48小时
    private static final int REFRESH_TOKEN_EXPIRE_HOURS = 24 * 7; // 刷新令牌7天

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 创建访问令牌
     */
    public String createToken(Long userId) {
        return createToken(userId, TOKEN_TYPE_ACCESS, ACCESS_TOKEN_EXPIRE_HOURS);
    }

    /**
     * 创建刷新令牌
     */
    public String createRefreshToken(Long userId) {
        return createToken(userId, TOKEN_TYPE_REFRESH, REFRESH_TOKEN_EXPIRE_HOURS);
    }

    /**
     * 创建指定类型的令牌
     */
    private String createToken(Long userId, String tokenType, int expireHours) {
        DateTime now = DateTime.now();
        DateTime expTime = now.offsetNew(DateField.HOUR, expireHours);

        Map<String, Object> payload = new HashMap<>();

        // 标准载荷
        payload.put(RegisteredPayload.ISSUED_AT, now);
        payload.put(RegisteredPayload.EXPIRES_AT, expTime);
        payload.put(RegisteredPayload.NOT_BEFORE, now);

        // 自定义载荷
        payload.put(Constant.USER_ID, userId);
        payload.put(TOKEN_TYPE, tokenType);

        String token = JWTUtil.createToken(payload, KEY.getBytes());
        log.info("生成 JWT {}：{}，用户ID：{}，有效期：{}小时",
                TOKEN_TYPE_ACCESS.equals(tokenType) ? "访问令牌" : "刷新令牌",
                token, userId, expireHours);
        return token;
    }

    /**
     * 验证令牌有效性（包含黑名单检查）
     */
    public boolean validate(String token) {
        try {
            // 检查黑名单
            if (isBlacklisted(token)) {
                log.warn("Token已被加入黑名单：{}", token);
                return false;
            }

            JWT jwt = JWTUtil.parseToken(token).setKey(KEY.getBytes());
            boolean validate = jwt.validate(0);
            log.debug("JWT token 校验结果：{}", validate);
            return validate;
        } catch (Exception e) {
            log.error("JWT token 校验异常：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 验证令牌并返回用户ID
     */
    public Long validateAndGetUserId(String token) {
        if (!validate(token)) {
            return null;
        }

        try {
            JSONObject payloads = getJSONObject(token);
            return payloads.getLong(Constant.USER_ID);
        } catch (Exception e) {
            log.error("获取用户ID失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 刷新访问令牌
     */
    public String refreshAccessToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!validate(refreshToken)) {
                throw new RuntimeException("刷新令牌无效");
            }

            // 检查令牌类型
            JSONObject payloads = getJSONObject(refreshToken);
            String tokenType = payloads.getStr(TOKEN_TYPE);
            if (!TOKEN_TYPE_REFRESH.equals(tokenType)) {
                throw new RuntimeException("非刷新令牌");
            }

            Long userId = payloads.getLong(Constant.USER_ID);
            if (userId == null) {
                throw new RuntimeException("无法获取用户ID");
            }

            // 将旧的刷新令牌加入黑名单
            addToBlacklist(refreshToken);

            // 生成新的访问令牌和刷新令牌
            String newAccessToken = createToken(userId);
            String newRefreshToken = createRefreshToken(userId);

            log.info("刷新令牌成功，用户ID：{}", userId);
            return newAccessToken;
        } catch (Exception e) {
            log.error("刷新令牌失败：{}", e.getMessage());
            throw new RuntimeException("刷新令牌失败", e);
        }
    }

    /**
     * 获取令牌中的用户ID
     */
    public static Long getUserId(String token) {
        try {
            JSONObject payloads = getJSONObject(token);
            return payloads.getLong(Constant.USER_ID);
        } catch (Exception e) {
            log.error("获取用户ID失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取令牌类型
     */
    public static String getTokenType(String token) {
        try {
            JSONObject payloads = getJSONObject(token);
            return payloads.getStr(TOKEN_TYPE);
        } catch (Exception e) {
            log.error("获取令牌类型失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取令牌剩余有效期（秒）
     */
    public static Long getTokenExpireSeconds(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token).setKey(KEY.getBytes());
            Object expiresAt = jwt.getPayload(RegisteredPayload.EXPIRES_AT);
            if (expiresAt instanceof Number) {
                long expireTime = ((Number) expiresAt).longValue();
                long currentTime = System.currentTimeMillis() / 1000;
                return Math.max(0, expireTime - currentTime);
            }
        } catch (Exception e) {
            log.error("获取令牌剩余有效期失败：{}", e.getMessage());
        }
        return 0L;
    }

    /**
     * 检查令牌是否即将过期（在指定时间内过期）
     */
    public static boolean isTokenExpiringSoon(String token, int thresholdMinutes) {
        Long expireSeconds = getTokenExpireSeconds(token);
        return expireSeconds > 0 && expireSeconds <= thresholdMinutes * 60L;
    }

    /**
     * 批量将令牌加入黑名单（用于用户修改密码等场景）
     */
    public void batchAddToBlacklist(Iterable<String> tokens) {
        if (tokens == null) {
            return;
        }

        int count = 0;
        for (String token : tokens) {
            try {
                addToBlacklist(token);
                count++;
            } catch (Exception e) {
                log.error("批量添加黑名单失败，token: {}", token, e);
            }
        }
        log.info("批量添加黑名单完成，成功处理 {} 个令牌", count);
    }

    /**
     * 清理过期的黑名单令牌（可选，通常Redis会自动清理）
     */
    public void cleanExpiredBlacklist() {
        // Redis会自动清理过期的key，此方法主要用于日志记录
        log.info("黑名单清理功能由Redis自动处理");
    }

    /**
     * 获取黑名单数量（用于监控）
     */
    public Long getBlacklistCount() {
        try {
            // 使用keys命令获取黑名单数量（注意：在生产环境中慎用keys命令）
            String pattern = Constant.TOKEN_BLACKLIST + ":*";
            Long count = redisTemplate.keys(pattern).stream().count();
            log.info("当前黑名单令牌数量：{}", count);
            return count;
        } catch (Exception e) {
            log.error("获取黑名单数量失败：{}", e.getMessage());
            return 0L;
        }
    }

    /**
     * 从请求中获取令牌（增强版）
     */
    public static String getAccessToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        // 1. 从Header中获取
        String accessToken = request.getHeader("Authorization");
        if (StringUtils.isNotBlank(accessToken) && accessToken.startsWith("Bearer ")) {
            return accessToken.substring(7).trim();
        }

        // 2. 从参数中获取
        accessToken = request.getParameter("accessToken");
        if (StringUtils.isNotBlank(accessToken)) {
            return accessToken.trim();
        }

        // 3. 从Cookie中获取（可选）
        /*
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        */

        return null;
    }

    /**
     * 验证令牌并检查类型
     */
    public boolean validateTokenType(String token, String expectedType) {
        if (!validate(token)) {
            return false;
        }

        String actualType = getTokenType(token);
        return expectedType.equals(actualType);
    }

    /**
     * 生成令牌指纹（用于增强安全性）
     */
    public static String generateTokenFingerprint(String token) {
        try {
            // 简单的指纹生成，实际可以使用更复杂的算法
            return Integer.toHexString(token.hashCode());
        } catch (Exception e) {
            log.error("生成令牌指纹失败：{}", e.getMessage());
            return null;
        }
    }

    // 以下为原有方法，保持不变但添加了详细日志

    public static JSONObject getJSONObject(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token).setKey(KEY.getBytes());
            JSONObject payloads = jwt.getPayloads();
            payloads.remove(RegisteredPayload.ISSUED_AT);
            payloads.remove(RegisteredPayload.EXPIRES_AT);
            payloads.remove(RegisteredPayload.NOT_BEFORE);
            log.debug("根据 token 获取原始内容：{}", payloads);
            return payloads;
        } catch (Exception e) {
            log.error("解析令牌失败：{}", e.getMessage());
            throw new RuntimeException("令牌解析失败", e);
        }
    }

    /**
     * 将Token加入黑名单
     */
    public void addToBlacklist(String token) {
        if (StringUtils.isBlank(token)) {
            return;
        }

        try {
            // 移除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7).trim();
            }

            if (!isValidTokenFormat(token)) {
                throw new IllegalArgumentException("Token格式错误");
            }

            JWT jwt = JWTUtil.parseToken(token).setKey(KEY.getBytes());
            long expireTime = getExpirationTime(jwt);
            long now = System.currentTimeMillis() / 1000;
            long ttl = Math.max(0, expireTime - now);

            if (ttl <= 0) {
                ttl = Constant.TOKEN_BLACKLIST_EXPIRE_TIME;
            }

            String key = Constant.TOKEN_BLACKLIST + ":" + token;
            redisTemplate.opsForValue().set(key, "1", ttl, TimeUnit.SECONDS);
            log.info("Token已加入黑名单，剩余有效期：{}秒", ttl);
        } catch (Exception e) {
            log.error("添加Token到黑名单失败：{}", e.getMessage(), e);
            throw new RuntimeException("添加黑名单失败", e);
        }
    }

    /**
     * 检查Token是否在黑名单中
     */
    public boolean isBlacklisted(String token) {
        if (StringUtils.isBlank(token)) {
            return false;
        }

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7).trim();
            }

            String key = Constant.TOKEN_BLACKLIST + ":" + token;
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("检查黑名单失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 安全获取Token过期时间
     */
    private long getExpirationTime(JWT jwt) {
        Object expiresAt = jwt.getPayload(RegisteredPayload.EXPIRES_AT);
        if (expiresAt == null) {
            throw new IllegalArgumentException("Token中缺少过期时间");
        }

        try {
            if (expiresAt instanceof Number) {
                return ((Number) expiresAt).longValue();
            } else if (expiresAt instanceof String) {
                return Long.parseLong((String) expiresAt);
            } else {
                throw new IllegalArgumentException("不支持的过期时间格式: " + expiresAt.getClass());
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("无法转换过期时间: " + expiresAt, e);
        }
    }

    /**
     * 验证Token格式
     */
    private boolean isValidTokenFormat(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String[] parts = token.split("\\.");
        return parts.length == 3;
    }
}