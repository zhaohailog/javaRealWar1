package com.gongchuang.controller;


import com.gongchuang.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.UUID;

/**
 * 文件上传，下载
 */
@Tag(name = "文件上传下载")
@RestController
@RequestMapping("/common")
@Slf4j
public class CommonController {
    @Value("${file.download-path}")
    private String fFilePath;
    /**
     * 文件上传
     * @param file
     * @return
     */
    @Operation(summary = "文件上传")
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) throws IOException {
        // 获取原始文件名
        String fileName = file.getOriginalFilename();
        // . + 文件后缀名
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        // 文件名
        String filePath = UUID.randomUUID().toString() + suffix;
        // 创建目录，如果不存在
        File dest = new File(fFilePath + filePath);
        if (!dest.exists()) {
            dest.mkdirs();
        }
        // 转存
        file.transferTo(new File(fFilePath + filePath));
        // 将文件名返回给前端
        return R.success(filePath);

    }

    /**
     * 文件下载（图片）
     * @param name
     * @param response
     */
    @Operation(summary = "文件下载")
    @GetMapping("/download")
    public void download(String name, HttpServletResponse response) {
        log.info("下载文件名是：" + name);
        try {
            // 输入流，读文件
            FileInputStream fis = new FileInputStream(fFilePath + name);
            // 输出流，写给浏览器
            ServletOutputStream outputStream = response.getOutputStream();
            // 设置content-type,图片
            response.setContentType("image/jpeg");
            // 写
            outputStream.write(fis.readAllBytes());
            // 释放资源
            fis.close();
            outputStream.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
