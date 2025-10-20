package com.pro.proservice.utils;

import com.alibaba.fastjson2.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Result {
    /**
     * 成功返回（带数据）
     */
    public static String success(String msg, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 200);
        map.put("msg", msg);
        map.put("data", data);
        return JSONObject.toJSONString(map);
    }

    /**
     * 成功返回（无数据）- 重载方法
     */
    public static String success(String msg) {
        return success(msg, null);  // 调用上面的方法，data 传 null
    }

    /**
     * 未找到数据
     */
    public static String notFound(String msg) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 404);
        map.put("msg", msg);
        map.put("data", null);
        return JSONObject.toJSONString(map);
    }

    /**
     * 业务错误
     */
    public static String error(String msg) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 500);
        map.put("msg", msg);
        map.put("data", null);
        return JSONObject.toJSONString(map);
    }
}