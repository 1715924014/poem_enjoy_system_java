package com.poetry.forum.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传响应DTO
 *
 * @author Poetry Forum Team
 * @since 2025-01-07
 */
@Data
public class UploadResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件URL（完整访问地址）
     */
    private String url;

    /**
     * 文件名
     */
    private String filename;

    /**
     * 文件大小（字节）
     */
    private Long size;

    /**
     * 文件存储路径（OSS中的key）
     */
    private String key;
}
