package cn.kmbeast.config;

import cn.kmbeast.interceptor.JwtInterceptor;
import cn.kmbeast.interceptor.LoginStatusInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * API拦截器配置
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Value("${my-server.api-context-path}")
    private String API;

    @Resource
    private LoginStatusInterceptor loginStatusInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT拦截器 - 先执行，设置用户信息
        registry.addInterceptor(new JwtInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        API + "/user/login",
                        API + "/user/register",
                        API + "/user/reset-password",
                        API + "/email/code",
                        API + "/file/**",
                        API + "/pay/**",
                        API + "/chat/**",
                        "/swagger**/**",
                        "/webjars/**",
                        "/v2/api-docs/**",
                        "/swagger-resources/**",
                        "/doc/**",
                        "/*.html"
                );
                
        // 登录状态检查拦截器 - 后执行，使用已设置的用户信息
        registry.addInterceptor(loginStatusInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        API + "/user/login",
                        API + "/user/register",
                        API + "/user/reset-password",
                        API + "/email/code",
                        API + "/file/**",
                        API + "/pay/**",
                        API + "/chat/**",
                        "/swagger**/**",
                        "/webjars/**",
                        "/v2/api-docs/**",
                        "/swagger-resources/**",
                        "/doc/**",
                        "/*.html"
                );
    }
}
