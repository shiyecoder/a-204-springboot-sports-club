package com.yecao.club.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传业务逻辑层
 */
@Service
public class FileService {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件访问URL路径
     * @throws IOException 文件操作异常
     */
    public String upload(MultipartFile file) throws IOException {
        // 按日期生成文件夹路径（yyyy/MM/dd）
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        // 生成目标目录
        File destDir = new File(uploadPath + File.separator + datePath);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        // 获取文件后缀名
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 使用UUID生成唯一文件名
        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 保存文件到目标路径
        File destFile = new File(destDir, newFilename);
        file.transferTo(destFile);
        // 返回文件访问路径
        return "/files/" + datePath + "/" + newFilename;
    }
}
