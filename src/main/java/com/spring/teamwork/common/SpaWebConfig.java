package com.spring.teamwork.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.lang.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

/**
 * SPA 前端路由回退 + 缓存策略。
 * 1. Vue Router 使用 history 模式，直接访问/刷新 /witness/accept/xxx 这类前端路由
 *    需要回退到 index.html；开发期由 vite 处理，生产环境由本配置的 fallback 处理。
 * 2. index.html 必须 no-cache：否则浏览器缓存旧 HTML，会引用上一版已不存在的
 *    带哈希 JS（白屏）；带哈希的静态资源靠 Last-Modified 校验，304 代价极小。
 * 注意：/api/** 路径不命中静态资源时必须返回 null 交由后续处理器产生 404。
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // jar 外上传目录的静态映射（/uploads/xxx.png → upload-dir/xxx.png）
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + Paths.get(uploadDir).toAbsolutePath().normalize() + "/");

        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.noCache().cachePrivate())
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(@NonNull String resourcePath, @NonNull Resource location) throws IOException {
                        // jar 包内资源 isFile() 恒为 false，只能用 exists()+isReadable() 判断
                        if (resourcePath.isEmpty()) {
                            return new ClassPathResource("/static/index.html");
                        }
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (resourcePath.startsWith("api/")) {
                            return null;
                        }
                        return new ClassPathResource("/static/index.html");
                    }
                });
    }
}
