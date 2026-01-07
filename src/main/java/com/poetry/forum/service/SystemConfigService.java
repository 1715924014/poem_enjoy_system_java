package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.SystemConfig;
import com.poetry.forum.mapper.SystemConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统配置服务
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class SystemConfigService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    /**
     * 获取配置值(字符串)
     */
    public String getString(String configKey) {
        SystemConfig config = getConfigByKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 获取配置值(整数)
     */
    public Integer getInt(String configKey) {
        String value = getString(configKey);
        return value != null ? Integer.parseInt(value) : null;
    }

    /**
     * 获取配置值(布尔)
     */
    public Boolean getBoolean(String configKey) {
        String value = getString(configKey);
        return value != null ? Boolean.parseBoolean(value) : null;
    }

    /**
     * 获取配置值(带默认值)
     */
    public String getString(String configKey, String defaultValue) {
        String value = getString(configKey);
        return value != null ? value : defaultValue;
    }

    /**
     * 获取所有公开配置
     */
    public Map<String, String> getPublicConfigs() {
        QueryWrapper<SystemConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("is_public", 1);
        List<SystemConfig> configs = systemConfigMapper.selectList(wrapper);
        return configs.stream()
                .collect(Collectors.toMap(
                        SystemConfig::getConfigKey,
                        SystemConfig::getConfigValue
                ));
    }

    /**
     * 获取指定分组的配置
     */
    public List<SystemConfig> getConfigsByGroup(String groupName) {
        QueryWrapper<SystemConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("group_name", groupName);
        return systemConfigMapper.selectList(wrapper);
    }

    /**
     * 获取所有配置
     */
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.selectList(null);
    }

    /**
     * 更新配置
     */
    public void updateConfig(String configKey, String configValue) {
        SystemConfig config = getConfigByKey(configKey);
        if (config != null) {
            config.setConfigValue(configValue);
            systemConfigMapper.updateById(config);
            log.info("配置已更新: configKey={}, configValue={}", configKey, configValue);
        }
    }

    /**
     * 根据key获取配置
     */
    private SystemConfig getConfigByKey(String configKey) {
        QueryWrapper<SystemConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("config_key", configKey);
        return systemConfigMapper.selectOne(wrapper);
    }
}
