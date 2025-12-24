package io.sxw.api.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j + springdoc 分组配置
 * 访问：
 *  - Knife4j:        /doc.html#/
 *  - Swagger UI:     /swagger-ui/index.html
 *  - OpenAPI JSON:   /v3/api-docs
 */
@Configuration
public class Knife4jConfig {

    /** 全局 OpenAPI 信息（标题/描述/版本） */
    @Bean
    public OpenAPI smartCampusOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Campus API")
                        .description("智能校园助手后端 API 文档")
                        .version("1.0.0"))
                .externalDocs(new ExternalDocumentation()
                        .description("Swagger UI")
                        .url("/swagger-ui/index.html"));
    }

  /* ========= 分组（按各模块路径或包名）=========
     两种方式任选其一：
     1) 按路径匹配：pathsToMatch("/auth/**") …
     2) 按包名扫描：packagesToScan("io.sxw.auth.controller") …
     下面演示“路径匹配”，若你的控制器路径不同，请据实调整。
  */

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("auth")
                .pathsToMatch("/auth/**", "/profile/**", "/oauth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi chatApi() {
        return GroupedOpenApi.builder()
                .group("chat")
                .pathsToMatch("/chat/**","/ai/**")
                .build();
    }

    @Bean
    public GroupedOpenApi servicesApi() {
        return GroupedOpenApi.builder()
                .group("services")
                .pathsToMatch("/svc/**", "/timetable/**", "/grade/**", "/repair/**", "/card/**", "/notice/**")
                .build();
    }

    @Bean
    public GroupedOpenApi mcpApi() {
        return GroupedOpenApi.builder()
                .group("mcp")
                .pathsToMatch("/mcp/**")
                .build();
    }

    @Bean
    public GroupedOpenApi ragApi() {
        return GroupedOpenApi.builder()
                .group("rag")
                .pathsToMatch("/rag/**", "/rag/doc/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("admin")
                .pathsToMatch("/admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi miscApi() {
        return GroupedOpenApi.builder()
                .group("misc")
                .pathsToMatch("/**") // 兜底
                .pathsToExclude(
                        "/error", "/actuator/**",
                        "/swagger-ui/**", "/v3/api-docs/**", "/doc.html"
                )
                .build();
    }
}
