package io.sxw.auth.config;

import io.sxw.auth.interceptor.PublicParamInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class MyWebConfig implements WebMvcConfigurer {

    @Autowired
    private PublicParamInterceptor publicParamInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(publicParamInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/error"); // 排除错误页面
    }
}