package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.SensitiveWord;
import com.poetry.forum.mapper.SensitiveWordMapper;
import com.poetry.forum.util.SensitiveWordFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 敏感词服务
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class SensitiveWordService {

    @Autowired
    private SensitiveWordMapper sensitiveWordMapper;

    @Autowired
    private SensitiveWordFilter sensitiveWordFilter;

    /**
     * 初始化敏感词库
     */
    @PostConstruct
    public void initSensitiveWords() {
        QueryWrapper<SensitiveWord> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        List<SensitiveWord> words = sensitiveWordMapper.selectList(wrapper);

        List<String> wordList = words.stream()
                .map(SensitiveWord::getWord)
                .collect(Collectors.toList());

        sensitiveWordFilter.initSensitiveWords(wordList);
        log.info("敏感词库加载完成,共{}个", wordList.size());
    }

    /**
     * 检查文本是否包含敏感词
     */
    public boolean contains(String text) {
        return sensitiveWordFilter.contains(text);
    }

    /**
     * 替换文本中的敏感词
     */
    public String replace(String text) {
        return sensitiveWordFilter.replace(text);
    }

    /**
     * 获取文本中的敏感词
     */
    public List<String> getSensitiveWords(String text) {
        return sensitiveWordFilter.getSensitiveWords(text).stream().collect(Collectors.toList());
    }

    /**
     * 添加敏感词
     */
    public void addWord(String word, String type) {
        SensitiveWord sensitiveWord = new SensitiveWord();
        sensitiveWord.setWord(word);
        sensitiveWord.setType(type);
        sensitiveWord.setStatus(1);
        sensitiveWordMapper.insert(sensitiveWord);

        // 重新初始化敏感词库
        initSensitiveWords();
    }

    /**
     * 删除敏感词
     */
    public void deleteWord(Long id) {
        sensitiveWordMapper.deleteById(id);
        // 重新初始化敏感词库
        initSensitiveWords();
    }

    /**
     * 获取所有敏感词
     */
    public List<SensitiveWord> getAllWords() {
        return sensitiveWordMapper.selectList(null);
    }
}
