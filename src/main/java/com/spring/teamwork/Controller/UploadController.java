package com.spring.teamwork.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.model.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 凭证图片本地上传：POST /api/upload（multipart，字段名 file），
 * 保存到服务器 upload-dir 目录并通过 /uploads/** 静态映射对外访问，
 * 响应 data 为 { "url": "http://.../uploads/xxx.png" }，前端直接填入凭证图片数组
 */
@RestController
@RequestMapping("/api")
public class UploadController {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Value("${invite.base-url}")
    private String baseUrl;

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        StpUtil.checkLogin();

        if (file.isEmpty()) {
            throw new BizException("文件为空", 400);
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase()
                : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BizException("仅支持 jpg / png / gif / webp 图片", 400);
        }

        String filename = UUID.randomUUID() + "." + ext;
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Files.copy(file.getInputStream(), dir.resolve(filename));

        return Result.ok(Map.of("url", baseUrl + "/uploads/" + filename));
    }
}
