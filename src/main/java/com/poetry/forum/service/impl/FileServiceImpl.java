package com.poetry.forum.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件服务实现类
 *
 * @author Poetry Forum Team
 * @since 2025-01-07
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    /**
     * 头像最大大小（2MB）
     */
    private static final long AVATAR_MAX_SIZE = 2 * 1024 * 1024;

    /**
     * 图片最大大小（5MB）
     */
    private static final long IMAGE_MAX_SIZE = 5 * 1024 * 1024;

    /**
     * 允许的图片格式
     */
    private static final String[] ALLOWED_IMAGE_TYPES = {
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/jpg",
            "image/webp"
    };

    @Override
    public String uploadAvatar(MultipartFile file) {
        // 验证文件
        validateImageFile(file, AVATAR_MAX_SIZE);

        // 生成文件路径：avatar/年/月/UUID.扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String fileName = UUID.randomUUID().toString() + extension;
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fileKey = "avatar/" + datePath + "/" + fileName;

        // 上传到OSS
        return uploadToOSS(file, fileKey);
    }

    @Override
    public String uploadImage(MultipartFile file) {
        // 验证文件
        validateImageFile(file, IMAGE_MAX_SIZE);

        // 生成文件路径：image/年/月/UUID.扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String fileName = UUID.randomUUID().toString() + extension;
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fileKey = "image/" + datePath + "/" + fileName;

        // 上传到OSS
        return uploadToOSS(file, fileKey);
    }

    @Override
    public void deleteFile(String fileKey) {
        OSS ossClient = null;
        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

            if (ossClient.doesObjectExist(bucketName, fileKey)) {
                ossClient.deleteObject(bucketName, fileKey);
                log.info("文件删除成功: fileKey={}", fileKey);
            } else {
                log.warn("文件不存在，无需删除: fileKey={}", fileKey);
            }
        } catch (Exception e) {
            log.error("删除文件失败: fileKey={}", fileKey, e);
            throw new BusinessException("删除文件失败");
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 上传文件到OSS
     */
    private String uploadToOSS(MultipartFile file, String fileKey) {
        OSS ossClient = null;
        InputStream inputStream = null;

        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            inputStream = file.getInputStream();

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            // 上传文件
            ossClient.putObject(bucketName, fileKey, inputStream, metadata);

            // 构建访问URL（使用HTTPS）
            String url = "https://" + bucketName + "." + endpoint + "/" + fileKey;

            log.info("文件上传成功: fileKey={}, url={}", fileKey, url);
            return url;

        } catch (IOException e) {
            log.error("文件上传失败: fileKey={}", fileKey, e);
            throw new BusinessException("文件上传失败");
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("关闭输入流失败", e);
                }
            }
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 验证图片文件
     */
    private void validateImageFile(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件大小
        if (file.getSize() > maxSize) {
            String maxSizeMB = String.format("%.1f", maxSize / (1024.0 * 1024.0));
            throw new BusinessException("文件大小不能超过" + maxSizeMB + "MB");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        boolean isValidType = false;
        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (allowedType.equalsIgnoreCase(contentType)) {
                isValidType = true;
                break;
            }
        }

        if (!isValidType) {
            throw new BusinessException("只支持 JPG、PNG、GIF、WEBP 格式的图片");
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}
