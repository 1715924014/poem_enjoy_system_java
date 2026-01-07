package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.request.CreateWorkRequest;
import com.poetry.forum.dto.response.WorkDetailVO;
import com.poetry.forum.dto.response.WorkListVO;
import com.poetry.forum.service.WorkService;
import com.poetry.forum.common.PageResult;
import com.poetry.forum.dto.response.base.AuthorVO;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.Work;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.mapper.WorkMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 作品服务实现类
 */
@Service
@Slf4j
public class WorkServiceImpl implements WorkService {

    @Autowired
    private WorkMapper workMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public WorkDetailVO createWork(Long userId, CreateWorkRequest request) {
        // 1. 创建作品对象
        Work work = new Work();
        work.setUserId(userId);
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCipai(request.getCipai());
        work.setStatus(StrUtil.isBlank(request.getStatus()) ? "draft" : request.getStatus());
        work.setLikeCount(0);
        work.setCommentCount(0);
        work.setCollectCount(0);
        work.setViewCount(0);

        // 2. 如果是直接发布,设置发布时间
        if ("published".equals(work.getStatus())) {
            work.setPublishedAt(LocalDateTime.now());
        }

        workMapper.insert(work);

        // 3. 如果是发布状态,更新统计和经验值(暂时简化处理)
        if ("published".equals(work.getStatus())) {
            log.info("用户{}发布作品{}", userId, work.getId());
            // TODO: 更新user_stats.works_count
            // TODO: 增加经验值
            // TODO: 检查成就
        }

        return getWorkById(work.getId());
    }

    @Override
    @Transactional
    public WorkDetailVO updateWork(Long userId, Long workId, CreateWorkRequest request) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能编辑自己的作品");
        }

        // 3. 记录旧状态
        String oldStatus = work.getStatus();

        // 4. 更新字段
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCipai(request.getCipai());

        // 5. 处理状态变更
        String newStatus = StrUtil.isBlank(request.getStatus()) ? oldStatus : request.getStatus();
        work.setStatus(newStatus);

        // 从草稿变为发布
        if ("draft".equals(oldStatus) && "published".equals(newStatus)) {
            work.setPublishedAt(LocalDateTime.now());
            // TODO: 更新统计和经验值
            log.info("用户{}发布作品{}", userId, workId);
        }

        workMapper.updateById(work);

        return getWorkById(workId);
    }

    @Override
    @Transactional
    public void deleteWork(Long userId, Long workId) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的作品");
        }

        // 3. 物理删除
        workMapper.deleteById(workId);

        // 4. 如果是已发布作品,更新统计
        if ("published".equals(work.getStatus())) {
            // TODO: 更新user_stats.works_count
            log.info("用户{}删除已发布作品{}", userId, workId);
        }

        log.info("用户{}删除作品{}", userId, workId);
    }

    @Override
    @Transactional
    public WorkDetailVO publishWork(Long userId, Long workId) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能发布自己的作品");
        }

        // 3. 验证状态
        if ("published".equals(work.getStatus())) {
            throw new BusinessException("作品已发布");
        }

        // 4. 更新状态
        work.setStatus("published");
        work.setPublishedAt(LocalDateTime.now());
        workMapper.updateById(work);

        // 5. 处理发布逻辑
        // TODO: 更新user_stats.works_count
        // TODO: 增加经验值
        log.info("用户{}发布作品{}", userId, workId);

        return getWorkById(workId);
    }

    @Override
    public WorkDetailVO getWorkById(Long workId) {
        // 1. 查询数据库
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 查询作者信息
        User author = userMapper.selectById(work.getUserId());

        // 3. 异步增加浏览数
        if ("published".equals(work.getStatus())) {
            CompletableFuture.runAsync(() -> workMapper.incrementViewCount(workId));
        }

        // 4. 转换为VO
        WorkDetailVO vo = convertToDetailVO(work, author);

        // 5. 查询当前用户的交互状态(暂时省略)
        // Long userId = UserContext.getUserId();
        // if (userId != null) {
        //     vo.setIsLiked(isLiked(userId, workId));
        //     vo.setIsCollected(isCollected(userId, workId));
        // }

        return vo;
    }

    @Override
    public PageResult<WorkListVO> getWorkList(Long userId, String status, Integer page, Integer pageSize) {
        // 1. 构建查询条件
        QueryWrapper<Work> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);

        // 状态筛选 (all 表示不筛选状态)
        if (StrUtil.isNotBlank(status) && !"all".equals(status)) {
            wrapper.eq("status", status);
        }

        // 排序: 草稿按更新时间,已发布按发布时间
        if ("draft".equals(status)) {
            wrapper.orderByDesc("updated_at");
        } else {
            wrapper.orderByDesc("published_at", "created_at");
        }

        // 2. 分页查询
        Page<Work> pageObj = new Page<>(page, pageSize);
        Page<Work> result = workMapper.selectPage(pageObj, wrapper);

        // 3. 查询作者信息
        User author = userMapper.selectById(userId);

        // 4. 转换为VO
        List<WorkListVO> voList = result.getRecords().stream()
            .map(work -> convertToListVO(work, author))
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page, pageSize);
    }

    @Override
    public PageResult<WorkListVO> getPublicWorks(Integer page, Integer pageSize) {
        // 只查询已发布的作品
        QueryWrapper<Work> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "published");
        wrapper.orderByDesc("published_at");

        Page<Work> pageObj = new Page<>(page, pageSize);
        Page<Work> result = workMapper.selectPage(pageObj, wrapper);

        // 批量查询作者
        List<Long> userIds = result.getRecords().stream()
            .map(Work::getUserId)
            .distinct()
            .collect(Collectors.toList());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        }

        // 转换为VO
        Map<Long, User> finalUserMap = userMap;
        List<WorkListVO> voList = result.getRecords().stream()
            .map(work -> convertToListVO(work, finalUserMap.get(work.getUserId())))
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page, pageSize);
    }

    // ========== 私有方法 ==========

    private WorkDetailVO convertToDetailVO(Work work, User author) {
        WorkDetailVO vo = new WorkDetailVO();
        BeanUtils.copyProperties(work, vo);

        // 作者信息
        if (author != null) {
            vo.setAuthor(new AuthorVO(
                author.getId(),
                author.getUsername(),
                author.getAvatar(),
                author.getLevel()
            ));
        }

        return vo;
    }

    private WorkListVO convertToListVO(Work work, User author) {
        WorkListVO vo = new WorkListVO();
        BeanUtils.copyProperties(work, vo);

        // 作者信息
        if (author != null) {
            vo.setAuthor(new AuthorVO(
                author.getId(),
                author.getUsername(),
                author.getAvatar(),
                author.getLevel()
            ));
        }

        // 内容预览(前100字)
        if (StrUtil.isNotBlank(work.getContent()) && work.getContent().length() > 100) {
            vo.setContentPreview(work.getContent().substring(0, 100) + "...");
        } else {
            vo.setContentPreview(work.getContent());
        }

        return vo;
    }
}
