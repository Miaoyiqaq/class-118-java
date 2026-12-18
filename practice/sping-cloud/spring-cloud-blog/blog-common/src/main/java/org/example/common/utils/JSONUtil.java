package org.example.common.utils;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

@Slf4j
public class JSONUtil<T> {
    /**
     * 字符串转对象
     */
    public static <T> T parseJson(String json, Class<T> clazz) {
        if(!StringUtils.hasLength(json)){
            return null;
        }
        try {
            return JSON.parseObject(json, clazz);
        }
        catch (Exception e) {
            log.warn("转为对象出错,e:", e);
            return null;
        }
    }
    /**
     * 对象转字符串
     */
    public static String toJson(Object object) {
        try {

            return object == null ? null : JSON.toJSONString(object);
        }
        catch (Exception e) {
            log.warn("转换JSON出错,e:", e);
            return null;
        }
    }
}
