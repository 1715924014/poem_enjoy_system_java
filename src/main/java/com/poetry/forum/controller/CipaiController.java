package com.poetry.forum.controller;

import com.poetry.forum.dto.response.CipaiVO;
import com.poetry.forum.service.CipaiService;
import com.poetry.forum.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 词牌控制器
 */
@RestController
@RequestMapping("/cipai")
@Slf4j
public class CipaiController {

    @Autowired
    private CipaiService cipaiService;

    /**
     * 获取所有词牌
     */
    @GetMapping("/list")
    public Result<List<CipaiVO>> getCipaiList() {
        List<CipaiVO> list = cipaiService.getCipaiList();
        return Result.success(list);
    }

    /**
     * 获取词牌详情
     */
    @GetMapping("/{id}")
    public Result<CipaiVO> getCipaiById(@PathVariable Integer id) {
        CipaiVO vo = cipaiService.getCipaiById(id);
        return Result.success(vo);
    }

    /**
     * 搜索词牌
     */
    @GetMapping("/search")
    public Result<List<CipaiVO>> searchCipai(@RequestParam String q) {
        List<CipaiVO> list = cipaiService.searchCipai(q);
        return Result.success(list);
    }
}
