package io.sxw.api.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration("mpCentralConfig")
@MapperScan(basePackages = {
        "io.sxw.auth.mapper",
        "io.sxw.chat.mapper",
        "io.sxw.services.mapper",
        "io.sxw.rag.mapper",
        "io.sxw.admin.mapper"
})
public class MybatisPlusCentralConfig { }
