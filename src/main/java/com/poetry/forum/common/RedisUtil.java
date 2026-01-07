package com.poetry.forum.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // =============================  基本操作  =============================

    /**
     * 设置缓存
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("Redis设置失败: key={}", key, e);
        }
    }

    /**
     * 设置缓存并设置过期时间
     *
     * @param key     键
     * @param value   值
     * @param timeout 过期时间(秒)
     */
    public void set(String key, Object value, long timeout) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Redis设置失败: key={}", key, e);
        }
    }

    /**
     * 获取缓存
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis获取失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 键
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Redis删除失败: key={}", key, e);
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 键集合
     */
    public void delete(Collection<String> keys) {
        try {
            redisTemplate.delete(keys);
        } catch (Exception e) {
            log.error("Redis批量删除失败", e);
        }
    }

    /**
     * 判断 key 是否存在
     *
     * @param key 键
     * @return true-存在 false-不存在
     */
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("Redis判断key存在失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 设置过期时间
     *
     * @param key     键
     * @param timeout 过期时间(秒)
     * @return true-成功 false-失败
     */
    public Boolean expire(String key, long timeout) {
        try {
            return redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Redis设置过期时间失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 键
     * @return 过期时间(秒)
     */
    public Long getExpire(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Redis获取过期时间失败: key={}", key, e);
            return -1L;
        }
    }

    // =============================  String 操作  =============================

    /**
     * 递增
     *
     * @param key 键
     * @return 递增后的值
     */
    public Long increment(String key) {
        try {
            return redisTemplate.opsForValue().increment(key);
        } catch (Exception e) {
            log.error("Redis递增失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 递增指定值
     *
     * @param key   键
     * @param delta 增量
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        try {
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            log.error("Redis递增失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 递减
     *
     * @param key 键
     * @return 递减后的值
     */
    public Long decrement(String key) {
        try {
            return redisTemplate.opsForValue().decrement(key);
        } catch (Exception e) {
            log.error("Redis递减失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 递减指定值
     *
     * @param key   键
     * @param delta 减量
     * @return 递减后的值
     */
    public Long decrement(String key, long delta) {
        try {
            return redisTemplate.opsForValue().decrement(key, delta);
        } catch (Exception e) {
            log.error("Redis递减失败: key={}", key, e);
            return 0L;
        }
    }

    // =============================  Hash 操作  =============================

    /**
     * 获取 Hash 中的值
     *
     * @param key     键
     * @param hashKey Hash键
     * @return 值
     */
    public Object hGet(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (Exception e) {
            log.error("Redis Hash获取失败: key={}, hashKey={}", key, hashKey, e);
            return null;
        }
    }

    /**
     * 设置 Hash 中的值
     *
     * @param key     键
     * @param hashKey Hash键
     * @param value   值
     */
    public void hSet(String key, String hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
        } catch (Exception e) {
            log.error("Redis Hash设置失败: key={}, hashKey={}", key, hashKey, e);
        }
    }

    /**
     * 删除 Hash 中的值
     *
     * @param key     键
     * @param hashKeys Hash键集合
     */
    public void hDelete(String key, Object... hashKeys) {
        try {
            redisTemplate.opsForHash().delete(key, hashKeys);
        } catch (Exception e) {
            log.error("Redis Hash删除失败: key={}", key, e);
        }
    }

    /**
     * 判断 Hash 中是否存在该 hashKey
     *
     * @param key     键
     * @param hashKey Hash键
     * @return true-存在 false-不存在
     */
    public Boolean hHasKey(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().hasKey(key, hashKey);
        } catch (Exception e) {
            log.error("Redis Hash判断存在失败: key={}, hashKey={}", key, hashKey, e);
            return false;
        }
    }

    // =============================  Set 操作  =============================

    /**
     * 向 Set 中添加元素
     *
     * @param key    键
     * @param values 值集合
     * @return 添加成功的数量
     */
    public Long sAdd(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("Redis Set添加失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 获取 Set 中的所有元素
     *
     * @param key 键
     * @return 元素集合
     */
    public Object sMembers(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("Redis Set获取失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 判断 Set 中是否存在该元素
     *
     * @param key   键
     * @param value 值
     * @return true-存在 false-不存在
     */
    public Boolean sIsMember(String key, Object value) {
        try {
            return redisTemplate.opsForSet().isMember(key, value);
        } catch (Exception e) {
            log.error("Redis Set判断存在失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取 Set 的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long sSize(String key) {
        try {
            return redisTemplate.opsForSet().size(key);
        } catch (Exception e) {
            log.error("Redis Set获取长度失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 删除 Set 中的元素
     *
     * @param key    键
     * @param values 值集合
     * @return 删除成功的数量
     */
    public Long sRemove(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            log.error("Redis Set删除失败: key={}", key, e);
            return 0L;
        }
    }
}