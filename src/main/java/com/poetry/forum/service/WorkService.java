package com.poetry.forum.service;

import com.poetry.forum.dto.request.CreateWorkRequest;
import com.poetry.forum.dto.response.WorkDetailVO;
import com.poetry.forum.dto.response.WorkListVO;
import com.poetry.forum.common.PageResult;

/**
 * 作品服务接口
 */
public interface WorkService {

    /**
     * 创建作品(草稿或直接发布)
     */
    WorkDetailVO createWork(Long userId, CreateWorkRequest request);

    /**
     * 更新作品
     */
    WorkDetailVO updateWork(Long userId, Long workId, CreateWorkRequest request);

    /**
     * 删除作品(物理删除)
     */
    void deleteWork(Long userId, Long workId);

    /**
     * 发布草稿
     */
    WorkDetailVO publishWork(Long userId, Long workId);

    /**
     * 获取作品详情
     */
    WorkDetailVO getWorkById(Long workId);

    /**
     * 获取用户作品列表
     */
    PageResult<WorkListVO> getWorkList(Long userId, String status, Integer page, Integer pageSize);

    /**
     * 获取公开作品列表(已发布)
     */
    PageResult<WorkListVO> getPublicWorks(Integer page, Integer pageSize);
}
