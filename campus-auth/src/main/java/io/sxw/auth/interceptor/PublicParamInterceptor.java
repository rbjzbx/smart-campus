package io.sxw.auth.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.sxw.auth.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;

/**
 * 公共参数拦截器
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PublicParamInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    // 定义不需要校验Token的公开接口路径
    private static final Set<String> EXCLUDED_PATHS = new HashSet<>();

    static {
        // 认证相关接口（公开）
        EXCLUDED_PATHS.add("/auth/password/login");
        EXCLUDED_PATHS.add("/auth/sms/send");
        EXCLUDED_PATHS.add("/auth/sms/login");
        EXCLUDED_PATHS.add("/oauth/login");

        // 静态资源和API文档
        EXCLUDED_PATHS.add("/favicon.ico");
        EXCLUDED_PATHS.add("/v3/api-docs");
        EXCLUDED_PATHS.add("/doc.html");

        // AI服务的健康检查和模型列表（公开）
        EXCLUDED_PATHS.add("/ai/health");
        EXCLUDED_PATHS.add("/ai/models");

        // RAG文档列表查询（公开）
        EXCLUDED_PATHS.add("/rag/doc/list");
        EXCLUDED_PATHS.add("/rag/query");

        // MCP元数据查询（公开）
        EXCLUDED_PATHS.add("/mcp/meta");

        // 公告列表查询（公开）
        EXCLUDED_PATHS.add("/svc/notice/list");
    }

    // 定义需要路径前缀匹配的公开接口
    private static final Set<String> EXCLUDED_PREFIXES = new HashSet<>();

    static {
        EXCLUDED_PREFIXES.add("/webjars/");
        EXCLUDED_PREFIXES.add("/swagger");
        EXCLUDED_PREFIXES.add("/doc.html");
        EXCLUDED_PREFIXES.add("/v3/api-docs");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        log.debug("拦截请求: {} {}", method, requestURI);

        // 检查是否为公开接口
        if (isPublicInterface(requestURI)) {
            log.debug("公开接口，跳过Token验证: {}", requestURI);
            return true;
        }

        // 从请求头中获取 Token
        String token = getTokenFromRequest(request);

        if (StringUtils.isBlank(token)) {
            log.warn("Token为空，拒绝访问: {}", requestURI);
            return sendErrorResponse(response, "Token不能为空", 401);
        }

        // 检查Token是否在黑名单中
        if (jwtUtil.isBlacklisted(token)) {
            log.warn("Token已被注销: {}", requestURI);
            return sendErrorResponse(response, "Token已被注销", 401);
        }

        // 验证 Token 有效性
        if (!jwtUtil.validate(token)) {
            log.warn("Token无效或已过期: {}", requestURI);
            return sendErrorResponse(response, "Token无效或已过期", 401);
        }

        try {
            // 从 Token 中提取用户信息
            Long userId = extractUserIdFromToken(token);

            if (userId == null) {
                log.warn("无法从Token中提取用户信息: {}", requestURI);
                return sendErrorResponse(response, "无法从Token中提取用户信息", 401);
            }

            // 将用户ID和Token放入请求属性中，供后续使用
            request.setAttribute("userId", userId);
            request.setAttribute("token", token);

            log.info("用户ID: {} 访问接口: {} {}", userId, method, requestURI);
            return true;

        } catch (Exception e) {
            log.error("Token解析异常: {}, URI: {}", e.getMessage(), requestURI, e);
            return sendErrorResponse(response, "Token解析失败", 401);
        }
    }

    /**
     * 检查是否为公开接口
     */
    private boolean isPublicInterface(String requestURI) {
        // 精确匹配排除路径
        if (EXCLUDED_PATHS.contains(requestURI)) {
            return true;
        }

        // 前缀匹配排除路径
        for (String prefix : EXCLUDED_PREFIXES) {
            if (requestURI.startsWith(prefix)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 优先从Authorization头获取
        String token = request.getHeader("Authorization");
        if (StringUtils.isNotBlank(token) && token.startsWith("Bearer ")) {
            return token.substring(7).trim();
        }

        // 其次从token参数获取
        token = request.getParameter("token");
        if (StringUtils.isNotBlank(token)) {
            return token.trim();
        }

        // 从X-Auth-Token头获取（兼容其他客户端）
        token = request.getHeader("X-Auth-Token");
        if (StringUtils.isNotBlank(token)) {
            return token.trim();
        }

        // 从X-UID头获取（部分接口使用）
        token = request.getHeader("X-UID");
        if (StringUtils.isNotBlank(token)) {
            return token.trim();
        }

        return null;
    }

    /**
     * 发送错误响应
     */
    private boolean sendErrorResponse(HttpServletResponse response, String message, int statusCode) throws Exception {
        try {
            response.setStatus(statusCode);
            response.setContentType("application/json;charset=utf-8");
            response.setCharacterEncoding("UTF-8");

            String errorJson = String.format("{\"code\":%d,\"message\":\"%s\",\"data\":null}",
                    statusCode, message);

            PrintWriter out = response.getWriter();
            out.write(errorJson);
            out.flush();
            out.close();

            return false;
        } catch (Exception e) {
            log.error("发送错误响应失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从Token中提取用户ID（增强版）
     */
    private Long extractUserIdFromToken(String token) {
        try {
            cn.hutool.json.JSONObject payload = JwtUtil.getJSONObject(token);
            Object userIdObj = payload.get("userId");

            if (userIdObj == null) {
                log.warn("Token中未找到userId字段");
                return null;
            }

            // 处理NumberWithFormat类型
            if (userIdObj instanceof cn.hutool.core.convert.NumberWithFormat) {
                return ((cn.hutool.core.convert.NumberWithFormat) userIdObj).longValue();
            }
            // 处理其他数字类型
            else if (userIdObj instanceof Number) {
                return ((Number) userIdObj).longValue();
            }
            // 处理字符串类型
            else if (userIdObj instanceof String) {
                try {
                    return Long.parseLong((String) userIdObj);
                } catch (NumberFormatException e) {
                    log.warn("用户ID格式错误: {}", userIdObj);
                    return null;
                }
            } else {
                log.warn("不支持的userId类型: {}", userIdObj.getClass().getName());
                return null;
            }
        } catch (Exception e) {
            log.error("提取用户ID失败: {}", e.getMessage());
            return null;
        }
    }
}