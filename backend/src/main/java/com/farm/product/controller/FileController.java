package com.farm.product.controller;

import com.farm.product.util.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理图片等文件的上传，保存到服务器磁盘并返回访问路径
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传的物理路径 */
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/";

    /**
     * 上传文件
     * 使用UUID重命名文件避免重名，保存到指定磁盘目录
     * 返回可通过WebMvcConfig静态资源映射访问的URL路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }

            // 创建上传目录（如果不存在）
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 获取原始文件名的后缀
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成UUID文件名
            String newFilename = UUID.randomUUID().toString() + suffix;

            // 保存文件到磁盘
            File dest = new File(UPLOAD_DIR + newFilename);
            file.transferTo(dest);

            // 返回可访问的URL路径（对应WebMvcConfig中的静态资源映射）
            String url = "/upload/" + newFilename;
            return Result.success("上传成功", url);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
