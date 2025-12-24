package io.sxw.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(scanBasePackages = {"io.sxw"})
@MapperScan({
        "io.sxw.auth.mapper",
        "io.sxw.chat.mapper",
        "io.sxw.services.mapper",
        "io.sxw.rag.mapper",
        "io.sxw.admin.mapper"
})
public class ApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
