package org.example.common.utils;


import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

@Slf4j
public class Redis {

    private StringRedisTemplate redisTemplate;
    private static final String REDIS_SPLIT = ":";
    private static final String REDIS_DEFAULT_PREFIX = "DEFAULT";

    public Redis(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * redis get
     */
    public String get(String key) {
        try {
            return key==null ? null : redisTemplate.opsForValue().get(key);

        } catch (Exception e) {
            log.warn("redis get error, key:{}", key);
            return null;
        }
    }
    /**
     * redis hasKey
     */
    public  boolean hasKey(String key) {
        try {
            return key != null && redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.warn("redis hasKey error, key:{}", key);
            return false;
        }
    }

    /**
     * set key
     * @param timeout 数据有效期为多少秒
     */
    public  boolean set(String key, String value, long timeout){
        try {
            if(timeout <= 0){
                log.warn("超时时间不得小于等于0,timeout:{}", timeout);
            }
            if(key != null && value != null){
                redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("redis set error, key:{}, value:{}, timeout{}", key, value, timeout);
            return false;
        }
    }

    /**
     * get key
     */
    public  boolean set(String key, String value){
        try {
            if(key != null && value != null){
                redisTemplate.opsForValue().set(key, value);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("redis set error, key:{}, value:{}", key, value);
            return false;
        }
    }
    public String buildKey(String prefix, String... args) {
        if(prefix == null) {
            prefix = REDIS_DEFAULT_PREFIX;
        }
        StringBuilder key = new StringBuilder();
        key.append(prefix);
        if(args != null) {
            for(String arg : args) {
                key.append(REDIS_SPLIT).append(arg);
            }
        }
        return key.toString();
    }
}
