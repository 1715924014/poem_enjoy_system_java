package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.entity.Post;
import com.poetry.forum.entity.Report;
import com.poetry.forum.entity.ReportStats;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.ReportMapper;
import com.poetry.forum.mapper.ReportStatsMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 举报服务
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private ReportStatsMapper reportStatsMapper;

    @Autowired
    private PostMapper postMapper;

    /**
     * 举报阈值
     */
    private static final int PENDING_THRESHOLD = 5;  // 5次举报待处理
    private static final int AUTO_DELETE_THRESHOLD = 10;  // 10次举报自动删除

    /**
     * 创建举报
     *
     * @param reporterId 举报人ID
     * @param targetType 举报对象类型
     * @param targetId 举报对象ID
     * @param reason 举报原因
     * @param description 举报描述
     */
    @Transactional
    public void createReport(Long reporterId, String targetType, Long targetId,
                             String reason, String description) {
        log.info("创建举报: reporterId={}, targetType={}, targetId={}, reason={}",
                reporterId, targetType, targetId, reason);

        // 检查是否已举报过
        Report existingReport = reportMapper.selectByUserAndTarget(reporterId, targetType, targetId);
        if (existingReport != null) {
            throw new IllegalStateException("您已经举报过该内容");
        }

        // 创建举报记录
        Report report = new Report();
        report.setUserId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReason(reason);
        report.setDescription(description);
        report.setStatus("pending");
        reportMapper.insert(report);

        // 更新统计信息
        updateReportStats(targetType, targetId);

        // 检查是否需要自动处理
        checkAutoHandle(targetType, targetId);

        log.info("举报创建成功: reportId={}", report.getId());
    }

    /**
     * 更新举报统计
     */
    private void updateReportStats(String targetType, Long targetId) {
        ReportStats stats = reportStatsMapper.selectByTarget(targetType, targetId);

        if (stats == null) {
            // 创建新的统计记录
            stats = new ReportStats();
            stats.setTargetType(targetType);
            stats.setTargetId(targetId);
            stats.setReportCount(1);
            stats.setPendingCount(1);
            reportStatsMapper.insert(stats);
        } else {
            // 更新统计
            stats.setReportCount(stats.getReportCount() + 1);
            stats.setPendingCount(stats.getPendingCount() + 1);
            reportStatsMapper.updateById(stats);
        }
    }

    /**
     * 检查是否需要自动处理
     * 规则: 5次举报待处理,10次举报自动删除
     */
    private void checkAutoHandle(String targetType, Long targetId) {
        ReportStats stats = reportStatsMapper.selectByTarget(targetType, targetId);
        if (stats == null) {
            return;
        }

        int reportCount = stats.getReportCount();

        // 10次举报自动删除内容
        if (reportCount >= AUTO_DELETE_THRESHOLD) {
            autoDeleteContent(targetType, targetId);
            updateAllReportsStatus(targetType, targetId, "resolved", "达到自动删除阈值");
        }
        // 5次举报标记为待处理
        else if (reportCount >= PENDING_THRESHOLD) {
            log.warn("内容达到待处理阈值: targetType={}, targetId={}, reportCount={}",
                    targetType, targetId, reportCount);
            // 可以发送通知给管理员
        }
    }

    /**
     * 自动删除内容
     */
    private void autoDeleteContent(String targetType, Long targetId) {
        log.warn("自动删除内容: targetType={}, targetId={}", targetType, targetId);

        try {
            if ("post".equals(targetType)) {
                // 删除帖子(设置status为0-已删除)
                Post post = postMapper.selectById(targetId);
                if (post != null) {
                    post.setStatus(0);
                    postMapper.updateById(post);
                }
            }
            // TODO: 处理其他类型(work, comment, user)
        } catch (Exception e) {
            log.error("自动删除内容失败: targetType={}, targetId={}", targetType, targetId, e);
        }
    }

    /**
     * 更新所有相关举报的状态
     */
    private void updateAllReportsStatus(String targetType, Long targetId,
                                        String status, String handleResult) {
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        wrapper.eq("target_type", targetType)
               .eq("target_id", targetId)
               .eq("status", "pending");

        List<Report> reports = reportMapper.selectList(wrapper);
        for (Report report : reports) {
            report.setStatus(status);
            report.setHandleResult(handleResult);
            report.setHandledAt(LocalDateTime.now());
            reportMapper.updateById(report);
        }
    }

    /**
     * 获取待处理的举报列表
     */
    public List<Report> getPendingReports(Integer page, Integer size) {
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "pending")
               .orderByAsc("created_at");

        Page<Report> pager = new Page<>(page, size);
        Page<Report> resultPage = reportMapper.selectPage(pager, wrapper);

        return resultPage.getRecords();
    }

    /**
     * 处理举报
     *
     * @param reportId 举报ID
     * @param handlerId 处理人ID
     * @param status 处理状态: resolved-已处理 rejected-已驳回
     * @param handleResult 处理结果
     */
    @Transactional
    public void handleReport(Long reportId, Long handlerId, String status, String handleResult) {
        log.info("处理举报: reportId={}, handlerId={}, status={}", reportId, handlerId, status);

        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new IllegalArgumentException("举报记录不存在");
        }

        report.setStatus(status);
        report.setHandlerId(handlerId);
        report.setHandleResult(handleResult);
        report.setHandledAt(LocalDateTime.now());
        reportMapper.updateById(report);

        // 更新待处理统计
        if (!"pending".equals(status)) {
            ReportStats stats = reportStatsMapper.selectByTarget(
                    report.getTargetType(), report.getTargetId());
            if (stats != null && stats.getPendingCount() > 0) {
                stats.setPendingCount(stats.getPendingCount() - 1);
                reportStatsMapper.updateById(stats);
            }
        }

        log.info("举报处理完成: reportId={}", reportId);
    }

    /**
     * 获取我的举报列表
     */
    public List<Report> getMyReports(Long reporterId, Integer page, Integer size) {
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", reporterId)
               .orderByDesc("created_at");

        Page<Report> pager = new Page<>(page, size);
        Page<Report> resultPage = reportMapper.selectPage(pager, wrapper);

        return resultPage.getRecords();
    }

    /**
     * 检查用户是否可以举报该对象
     */
    public boolean canReport(Long reporterId, String targetType, Long targetId) {
        // 检查是否已举报过
        Report existingReport = reportMapper.selectByUserAndTarget(
                reporterId, targetType, targetId);
        return existingReport == null;
    }
}
