package com.poetry.forum.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 *
 * @author Poetry Forum Team
 * @since 2025-01-07
 */
public interface FileService {

    /**
     * 上传头像
     *
     * @param file 文件
     * @return 文件URL
     */
    String uploadAvatar(MultipartFile file);

    /**
     * 上传图片
     *
     * @param file 文件
     * @return 文件URL
     */
    String uploadImage(MultipartFile file);

    /**
     * 删除文件
     *
     * @param fileKey 文件key（OSS中的路径）
     */
    void deleteFile(String fileKey);
}
