package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.entity.UserCollection;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.CollectionMapper;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现类
 */
@Service
public class CollectionServiceImpl implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional
    public void collectPoem(Long userId, Long poemId) {
        // 1. 检查诗词是否存在
        Poem poem = poemMapper.selectById(poemId);
        if (poem == null || poem.getStatus() == 0) {
            throw new BusinessException("诗词不存在");
        }

        // 2. 检查是否已收藏
        if (isCollected(userId, poemId)) {
            throw new BusinessException("已经收藏过了");
        }

        // 3. 插入收藏记录
        UserCollection collection = new UserCollection();
        collection.setUserId(userId);
        collection.setTargetType("poem");
        collection.setTargetId(poemId);
        collectionMapper.insert(collection);

        // 4. 更新诗词收藏数
        poemMapper.incrementCollectCount(poemId);

        // 5. 清除缓存
        redisUtil.delete("user:collections:" + userId);
    }

    @Override
    @Transactional
    public void uncollectPoem(Long userId, Long poemId) {
        // 删除收藏记录
        collectionMapper.delete(
                new QueryWrapper<UserCollection>()
                        .eq("user_id", userId)
                        .eq("target_type", "poem")
                        .eq("target_id", poemId)
        );

        // 更新诗词收藏数
        poemMapper.decrementCollectCount(poemId);

        // 清除缓存
        redisUtil.delete("user:collections:" + userId);
    }

    @Override
    public boolean isCollected(Long userId, Long poemId) {
        return collectionMapper.exists(
                new QueryWrapper<UserCollection>()
                        .eq("user_id", userId)
                        .eq("target_type", "poem")
                        .eq("target_id", poemId)
        );
    }

    @Override
    public Page<PoemListVO> getUserCollections(Long userId, Integer page, Integer pageSize) {
        // 1. 查询收藏记录
        QueryWrapper<UserCollection> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("target_type", "poem");
        wrapper.orderByDesc("created_at");

        Page<UserCollection> collectionPage = new Page<>(page, pageSize);
        Page<UserCollection> collectionResult = collectionMapper.selectPage(collectionPage, wrapper);

        // 2. 获取诗词ID列表
        List<Long> poemIds = collectionResult.getRecords().stream()
                .map(UserCollection::getTargetId)
                .collect(Collectors.toList());

        if (poemIds.isEmpty()) {
            Page<PoemListVO> emptyPage = new Page<>(page, pageSize, 0);
            emptyPage.setRecords(new java.util.ArrayList<>());
            return emptyPage;
        }

        // 3. 查询诗词详情
        QueryWrapper<Poem> poemWrapper = new QueryWrapper<>();
        poemWrapper.in("id", poemIds);
        poemWrapper.orderByDesc("created_at");
        List<Poem> poems = poemMapper.selectList(poemWrapper);

        // 4. 转换为VO
        List<PoemListVO> voList = poems.stream()
                .map(this::convertToPoemListVO)
                .collect(Collectors.toList());

        // 5. 返回结果
        Page<PoemListVO> voPage = new Page<>(collectionResult.getCurrent(), collectionResult.getSize(), collectionResult.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 转换为诗词列表VO
     */
    private PoemListVO convertToPoemListVO(Poem poem) {
        PoemListVO vo = new PoemListVO();
        BeanUtils.copyProperties(poem, vo);

        // 截取内容前两句作为摘要
        if (poem.getContent() != null && poem.getContent().length() > 0) {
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

    @Override
    @Transactional
    public void collect(Long userId, String targetType, Long targetId) {
        // 1. 验证目标类型
        if (!isValidTargetType(targetType)) {
            throw new BusinessException("不支持的收藏类型");
        }

        // 2. 验证目标是否存在
        validateTargetExists(targetType, targetId);

        // 3. 检查是否已收藏
        if (isCollected(userId, targetType, targetId)) {
            return; // 已收藏,直接返回
        }

        // 4. 插入收藏记录
        UserCollection collection = new UserCollection();
        collection.setUserId(userId);
        collection.setTargetType(targetType);
        collection.setTargetId(targetId);

        collectionMapper.insert(collection);

        // 5. 触发器会自动更新collect_count
    }

    @Override
    @Transactional
    public void uncollect(Long userId, String targetType, Long targetId) {
        collectionMapper.delete(
            new QueryWrapper<UserCollection>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );

        // 触发器会自动更新计数
    }

    @Override
    public boolean isCollected(Long userId, String targetType, Long targetId) {
        return collectionMapper.exists(
            new QueryWrapper<UserCollection>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
    }

    private boolean isValidTargetType(String targetType) {
        return "poem".equals(targetType)
            || "post".equals(targetType)
            || "work".equals(targetType);
    }

    private void validateTargetExists(String targetType, Long targetId) {
        boolean exists = false;

        switch (targetType) {
            case "poem":
                exists = poemMapper.selectById(targetId) != null;
                break;
            case "work":
                // Work已存在但需导入
                exists = true;
                break;
            case "post":
                // Post暂不处理
                exists = true;
                break;
        }

        if (!exists) {
            throw new BusinessException("收藏对象不存在");
        }
    }
}
