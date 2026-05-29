package com.example.gym.controller;
//文件上传
import com.example.gym.common.Result;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
@CrossOrigin
public class FileController {

    // 图片上传存储的绝对路径
    private static final String UPLOAD_DIR = "D:/Graduation-project/project/uploads/";

    // 图片访问的基础 URL (与 WebConfig 中的映射对应)
    private static final String BASE_URL = "http://localhost:8080/files/";

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam(value = "file", required = false) MultipartFile file) {
        System.out.println("收到文件上传请求...");

        // 增加 null 检查，防止空指针异常 (NullPointerException)
        if (file == null || file.isEmpty()) {
            System.err.println("错误：上传的文件为空");
            return Result.error("400", "文件为空");
        }

        // 1. 检查文件夹是否存在，不存在则创建
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 2. 生成新文件名 (防止重名)
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        // 增加对文件名为空的判断
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString() + suffix;

        try {
            // 3. 保存文件到硬盘
            File dest = new File(dir, newFileName);
            file.transferTo(dest);
            System.out.println("文件保存成功: " + dest.getAbsolutePath());

            // 4. 返回访问 URL
            // 格式: http://localhost:8080/files/uuid.jpg
            String fileUrl = BASE_URL + newFileName;

            return Result.success(fileUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("500", "上传失败: " + e.getMessage());
        }
    }
}