package io.sxw.auth.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http
                // 1. 禁用 CSRF（若为纯 API 服务）
                .csrf(csrf -> csrf.disable())
                // 或 2. 仅对登录接口禁用 CSRF（推荐）
                // .csrf(csrf -> csrf.ignoringRequestMatchers("/auth/**"))

                // 放行登录接口和 Swagger
                .authorizeHttpRequests(reg -> reg
                        .requestMatchers(
                                "/auth/**",                  // 放行所有认证接口
                                "/doc.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/ai/**",
                                "/admin/**",
                                "/oauth/**",
                                "/profile/**",
                                "/chat/**",
                                "/mcp/**",
                                "/rag/**",
                                "/svc/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                // 4. 无状态会话（适合 JWT）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }
}