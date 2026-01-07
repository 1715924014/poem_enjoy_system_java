package com.poetry.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.Result;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.service.PoemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 搜索控制器
 */
@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private PoemService poemService;

    /**
     * 搜索诗词
     */
    @GetMapping("/poems")
    public Result<Page<PoemListVO>> searchPoems(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<PoemListVO> result = poemService.searchPoems(q, page, pageSize);
        return Result.success(result);
    }
}
