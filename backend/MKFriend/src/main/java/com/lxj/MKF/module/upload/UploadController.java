package com.lxj.MKF.module.upload;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传")
public class UploadController {

    // 上传接口，前端formData.append("file", 文件)
    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public String upload(@RequestParam("file") MultipartFile file) throws Exception{
        // 1.获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 2.生成唯一文件名，防止重名覆盖：UUID + 后缀
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID() + suffix;

        // 3.保存路径（本地文件夹）
        String savePath = "D:/upload/" + fileName;
        file.transferTo(new File(savePath));

        // 4.返回访问url（本地测试，实际生产不要这么用）
        String url = "http://localhost:8080/upload/" + fileName;


        return url;
    }
}
