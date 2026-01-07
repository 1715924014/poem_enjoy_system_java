package com.poetry.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.request.PoemQueryRequest;
import com.poetry.forum.dto.response.PoemDetailVO;
import com.poetry.forum.dto.response.PoemListVO;

/**
 * 诗词服务接口
 */
public interface PoemService {

    /**
     * 获取诗词列表
     * @param request 查询请求
     * @return 分页结果
     */
    Page<PoemListVO> getPoemList(PoemQueryRequest request);

    /**
     * 获取诗词详情
     * @param poemId 诗词ID
     * @return 诗词详情
     */
    PoemDetailVO getPoemById(Long poemId);

    /**
     * 搜索诗词
     * @param keyword 关键词
     * @param page 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<PoemListVO> searchPoems(String keyword, Integer page, Integer pageSize);

    /**
     * 增加浏览数(异步)
     * @param poemId 诗词ID
     */
    void increaseViewCount(Long poemId);
}
