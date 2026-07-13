package cn.lenmotion.donut.system.config;

import cn.lenmotion.donut.system.interceptor.AppUserActiveInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class AppWebConfig implements WebMvcConfigurer {

    private final AppUserActiveInterceptor appUserActiveInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(appUserActiveInterceptor).addPathPatterns("/app/**");
    }
}
