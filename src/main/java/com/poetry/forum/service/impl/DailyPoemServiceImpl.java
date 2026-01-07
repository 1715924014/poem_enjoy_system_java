package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.dto.response.DailyPoemVO;
import com.poetry.forum.entity.DailyPoem;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.DailyPoemMapper;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.service.DailyPoemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 每日一诗服务实现类
 */
@Service
public class DailyPoemServiceImpl implements DailyPoemService {

    @Autowired
    private DailyPoemMapper dailyPoemMapper;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private RedisUtil redisUtil;

    private static final String CACHE_KEY_PREFIX = "daily_poem:";
    private static final int CACHE_EXPIRE_SECONDS = 86400; // 24小时

    @Override
    public DailyPoemVO getDailyPoem() {
        String today = LocalDate.now().toString();
        String cacheKey = CACHE_KEY_PREFIX + today;

        // 1. 先从Redis获取
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            // 如果缓存的是 DailyPoemVO，直接返回
            if (cached instanceof DailyPoemVO) {
                return (DailyPoemVO) cached;
            }
            // 如果缓存的是 Poem 实体（来自缓存预热），转换为 DailyPoemVO
            if (cached instanceof Poem) {
                Poem poem = (Poem) cached;
                DailyPoemVO vo = convertToDailyPoemVO(poem, today, "今日为您推荐这首佳作，值得细细品味。");
                // 重新缓存为 DailyPoemVO 格式
                redisUtil.set(cacheKey, vo, CACHE_EXPIRE_SECONDS);
                return vo;
            }
        }

        // 2. 查询数据库
        DailyPoem dailyPoem = dailyPoemMapper.selectOne(
                new QueryWrapper<DailyPoem>().eq("display_date", today)
        );

        // 3. 如果没有,随机选择一首
        if (dailyPoem == null) {
            dailyPoem = selectRandomPoem(today);
        }

        // 4. 查询诗词详情
        Poem poem = poemMapper.selectById(dailyPoem.getPoemId());
        if (poem == null) {
            throw new BusinessException("诗词数据异常");
        }

        // 5. 组装VO
        String reason = dailyPoem.getReason() != null ? dailyPoem.getReason() : "今日为您推荐这首佳作，值得细细品味。";
        DailyPoemVO vo = convertToDailyPoemVO(poem, today, reason);

        // 6. 缓存到Redis(24小时)
        redisUtil.set(cacheKey, vo, CACHE_EXPIRE_SECONDS);

        return vo;
    }

    /**
     * 随机选择一首诗词
     */
    private DailyPoem selectRandomPoem(String date) {
        // 优先选择经典名作
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.eq("is_classic", 1);
        wrapper.orderByAsc("RAND()");
        wrapper.last("LIMIT 1");

        Poem poem = poemMapper.selectOne(wrapper);

        // 如果没有经典作品,则随机选择
        if (poem == null) {
            wrapper = new QueryWrapper<>();
            wrapper.eq("status", 1);
            wrapper.orderByAsc("RAND()");
            wrapper.last("LIMIT 1");
            poem = poemMapper.selectOne(wrapper);
        }

        if (poem == null) {
            throw new BusinessException("暂无诗词数据");
        }

        // 创建每日一诗记录
        DailyPoem dailyPoem = new DailyPoem();
        dailyPoem.setPoemId(poem.getId());
        dailyPoem.setDisplayDate(LocalDate.parse(date));

        // 根据季节或主题生成推荐理由
        String reason = generateReason(poem);
        dailyPoem.setReason(reason);

        dailyPoemMapper.insert(dailyPoem);

        return dailyPoem;
    }

    /**
     * 生成推荐理由
     */
    private String generateReason(Poem poem) {
        String reason = "今日为您推荐";

        if (poem.getIsClassic() != null && poem.getIsClassic() == 1) {
            reason += "这首经典名作,";
        }

        if (StrUtil.isNotBlank(poem.getTheme())) {
            reason += poem.getTheme() + "佳作,";
        }

        reason += "值得细细品味。";

        return reason;
    }

    /**
     * 将 Poem 实体转换为 DailyPoemVO
     *
     * @param poem   诗词实体
     * @param date   日期
     * @param reason 推荐理由
     * @return DailyPoemVO
     */
    private DailyPoemVO convertToDailyPoemVO(Poem poem, String date, String reason) {
        DailyPoemVO vo = new DailyPoemVO();
        vo.setId(poem.getId());
        vo.setTitle(poem.getTitle());
        vo.setAuthor(poem.getAuthor());
        vo.setDynasty(poem.getDynasty());
        vo.setContent(poem.getContent());
        vo.setTranslation(poem.getTranslation());
        vo.setAppreciation(poem.getAppreciation());

        // 设置日期和推荐理由
        try {
            vo.setDisplayDate(LocalDate.parse(date));
        } catch (Exception e) {
            vo.setDisplayDate(LocalDate.now());
        }
        vo.setReason(reason);

        return vo;
    }
}
