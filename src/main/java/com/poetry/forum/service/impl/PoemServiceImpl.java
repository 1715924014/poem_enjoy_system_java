package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.PageResult;
import com.poetry.forum.dto.request.PoemQueryRequest;
import com.poetry.forum.dto.response.PoemDetailVO;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.CollectionMapper;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.service.PoemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 诗词服务实现类
 */
@Service
public class PoemServiceImpl implements PoemService {

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private CollectionMapper collectionMapper;

    @Override
    public Page<PoemListVO> getPoemList(PoemQueryRequest request) {
        // 1. 构建查询条件
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只查询正常状态的诗词

        // 朝代筛选
        if (StrUtil.isNotBlank(request.getDynasty())) {
            wrapper.eq("dynasty", request.getDynasty());
        }

        // 分类筛选
        if (StrUtil.isNotBlank(request.getCategory())) {
            wrapper.eq("category", request.getCategory());
        }

        // 主题筛选
        if (StrUtil.isNotBlank(request.getTheme())) {
            wrapper.eq("theme", request.getTheme());
        }

        // 作者筛选
        if (StrUtil.isNotBlank(request.getAuthor())) {
            wrapper.eq("author", request.getAuthor());
        }

        // 关键词搜索
        if (StrUtil.isNotBlank(request.getSearch())) {
            wrapper.and(w -> w
                    .like("title", request.getSearch())
                    .or().like("content", request.getSearch())
                    .or().like("author", request.getSearch())
            );
        }

        // 排序:经典优先,然后按创建时间倒序
        wrapper.orderByDesc("is_classic", "created_at");

        // 2. 分页查询
        Page<Poem> page = new Page<>(request.getPage(), request.getPageSize());
        Page<Poem> result = poemMapper.selectPage(page, wrapper);

        // 3. 转换为VO
        List<PoemListVO> voList = result.getRecords().stream()
                .map(this::convertToPoemListVO)
                .collect(Collectors.toList());

        // 4. 返回结果
        Page<PoemListVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public PoemDetailVO getPoemById(Long poemId) {
        // 1. 查询诗词
        Poem poem = poemMapper.selectById(poemId);
        if (poem == null || poem.getStatus() == 0) {
            throw new BusinessException("诗词不存在");
        }

        // 2. 异步增加浏览数
        this.increaseViewCount(poemId);

        // 3. 转换为VO
        PoemDetailVO vo = convertToPoemDetailVO(poem);

        return vo;
    }

    @Override
    public Page<PoemListVO> searchPoems(String keyword, Integer page, Integer pageSize) {
        if (StrUtil.isBlank(keyword)) {
            throw new BusinessException("搜索关键词不能为空");
        }

        // 使用LIKE模糊查询
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.and(w -> w
                .like("title", keyword)
                .or().like("content", keyword)
                .or().like("author", keyword)
        );

        // 按收藏数和浏览数排序(热度排序)
        wrapper.orderByDesc("collect_count", "view_count");

        Page<Poem> pageObj = new Page<>(page, pageSize);
        Page<Poem> result = poemMapper.selectPage(pageObj, wrapper);

        List<PoemListVO> voList = result.getRecords().stream()
                .map(this::convertToPoemListVO)
                .collect(Collectors.toList());

        Page<PoemListVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Async
    @Override
    public void increaseViewCount(Long poemId) {
        try {
            poemMapper.incrementViewCount(poemId);
        } catch (Exception e) {
            // 异步更新失败不影响主流程
            e.printStackTrace();
        }
    }

    /**
     * 转换为诗词列表VO
     */
    private PoemListVO convertToPoemListVO(Poem poem) {
        PoemListVO vo = new PoemListVO();
        BeanUtils.copyProperties(poem, vo);

        // 截取内容前两句作为摘要
        if (StrUtil.isNotBlank(poem.getContent())) {
            String[] lines = poem.getContent().split("\n");
            StringBuilder summary = new StringBuilder();
            for (int i = 0; i < Math.min(2, lines.length); i++) {
                if (summary.length() > 0) {
                    summary.append("\n");
                }
                summary.append(lines[i]);
            }
            vo.setContent(summary.toString());
        }

        return vo;
    }

    /**
     * 转换为诗词详情VO
     */
    private PoemDetailVO convertToPoemDetailVO(Poem poem) {
        PoemDetailVO vo = new PoemDetailVO();
        BeanUtils.copyProperties(poem, vo);

        // 设置默认值
        if (poem.getViewCount() == null) {
            vo.setViewCount(0);
        }
        if (poem.getCollectCount() == null) {
            vo.setCollectCount(0);
        }

        return vo;
    }
}
