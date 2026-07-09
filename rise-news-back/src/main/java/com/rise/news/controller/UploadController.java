package com.rise.news.controller;

import com.rise.news.common.BizException;
import com.rise.news.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            throw new BizException(400, "上传文件不能为空");
        }

        try {
            // Create directory if not exists
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Generate unique file name
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.lastIndexOf(".") > -1) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;

            // Save file using absolute path
            File dest = new File(uploadDir.toFile(), newFileName);
            file.transferTo(dest);

            // Construct URL
            // Ensure URL uses correct base path, usually handled via relative paths in frontend
            // However, returning a full path or absolute path from root is safe.
            String url = "/uploads/" + newFileName;

            return Result.success(url);

        } catch (IOException e) {
            e.printStackTrace();
            throw new BizException(500, "文件上传失败: " + e.getMessage());
        }
    }
}
