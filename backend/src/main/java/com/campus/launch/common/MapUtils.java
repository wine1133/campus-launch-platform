package com.campus.launch.common;

import cn.hutool.core.util.StrUtil;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MapUtils {
    private MapUtils() {}

    public static Map<String,Object> camelize(Map<String,Object> source) {
        Map<String,Object> result = new LinkedHashMap<>();
        if (source == null) return result;
        source.forEach((key, value) -> result.put(StrUtil.toCamelCase(key), value));
        return result;
    }

    public static String snake(String key) {
        return StrUtil.toUnderlineCase(key);
    }

    public static Long longValue(Object value) {
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        return Long.parseLong(value.toString());
    }

    public static Integer intValue(Object value, Integer fallback) {
        if (value == null || value.toString().isBlank()) return fallback;
        if (value instanceof Number number) return number.intValue();
        return Integer.parseInt(value.toString());
    }

    public static String string(Map<String,Object> body, String key) {
        Object value = body.get(key);
        return value == null ? null : value.toString();
    }
}
