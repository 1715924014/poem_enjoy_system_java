package com.poetry.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.request.PoemQueryRequest;
import com.poetry.forum.dto.response.DailyPoemVO;
import com.poetry.forum.dto.response.PoemDetailVO;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.service.CollectionService;
import com.poetry.forum.service.DailyPoemService;
import com.poetry.forum.service.PoemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 诗词控制器
 */
@RestController
@RequestMapping("/poems")
public class PoemController {

    @Autowired
    private PoemService poemService;

    @Autowired
    private DailyPoemService dailyPoemService;

    @Autowired
    private CollectionService collectionService;

    /**
     * 获取诗词列表
     */
    @GetMapping
    public Result<Page<PoemListVO>> getPoemList(@Validated PoemQueryRequest request) {
        Page<PoemListVO> result = poemService.getPoemList(request);
        return Result.success(result);
    }

    /**
     * 获取诗词详情
     */
    @GetMapping("/{id}")
    public Result<PoemDetailVO> getPoemById(@PathVariable Long id) {
        PoemDetailVO vo = poemService.getPoemById(id);

        // 查询收藏状态(如果用户已登录)
        Long userId = UserContext.getUserId();
        if (userId != null) {
            boolean isCollected = collectionService.isCollected(userId, id);
            vo.setCollected(isCollected);
        }

        return Result.success(vo);
    }

    /**
     * 获取每日一诗
     */
    @GetMapping("/daily")
    public Result<DailyPoemVO> getDailyPoem() {
        DailyPoemVO vo = dailyPoemService.getDailyPoem();
        return Result.success(vo);
    }

    /**
     * 收藏诗词
     */
    @PostMapping("/{id}/collect")
    public Result<Void> collectPoem(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.collectPoem(userId, id);
        return Result.success(null);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{id}/collect")
    public Result<Void> uncollectPoem(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.uncollectPoem(userId, id);
        return Result.success(null);
    }
}
