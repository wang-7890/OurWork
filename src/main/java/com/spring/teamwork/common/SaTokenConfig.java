package com.spring.teamwork.common;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {
    //登录权限配置
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            SaRouter.match("/api/**")
                    .notMatch(
                            "/api/auth/register",
                            "/api/auth/login",
                            "/api/square/**",
                            "/api/internal/**",
                            "/api/profile/credit/*",
                            "/api/demo/**",
                            "/api/witness-invites/*",   // GET 查邀请码公开（WitnessAccept 页面）
                            "/api/announcements/**"     // C 端公开读公告
                    )
                    .check(r -> StpUtil.checkLogin());
        }).isAnnotation(true)).addPathPatterns("/**");   // isAnnotation(true)：开启 @SaCheckRole 等注解鉴权
    }
//    跨域配置
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }


}
