package io.sxw.mcp.mcp.impl;

import io.sxw.mcp.mcp.McpService;
import io.sxw.mcp.util.HttpHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class WeatherMcp implements McpService {
    @Value("${app.weather.vendor:mock}")
    private String vendor; // mock | gaode | baidu
    @Value("${app.weather.key:}")
    private String key;


    @Override public String name(){ return "weather"; }


    @Override
    public Map<String, Object> call(Map<String, Object> params) {
        String city = String.valueOf(params.getOrDefault("city", "本校区"));
        if("mock".equalsIgnoreCase(vendor) || key==null || key.isBlank()){
            return Map.of(
                    "city", city,
                    "today", Map.of("temp", 21, "pop", 0.2, "wind", 2, "text", "多云"),
                    "future3d", List.of(
                            Map.of("day", 1, "temp", 23, "pop", 0.25),
                            Map.of("day", 2, "temp", 22, "pop", 0.30),
                            Map.of("day", 3, "temp", 19, "pop", 0.45)
                    )
            );
        }
// 示例：高德实况天气
        if("gaode".equalsIgnoreCase(vendor)){
            var j = HttpHelper.getJson("https://restapi.amap.com/v3/weather/weatherInfo",
                    Map.of("key", key, "city", city, "extensions", "base"), null);
// 解析示例，具体字段请以高德返回为准
            var lives = j.path("lives");
            String weather = lives.isArray() && lives.size()>0? lives.get(0).path("weather").asText(): "-";
            String temp = lives.isArray() && lives.size()>0? lives.get(0).path("temperature").asText(): "-";
            Map<String,Object> today = new HashMap<>();
            today.put("text", weather); today.put("temp", temp);
            return Map.of("city", city, "today", today);
        }
// 其它厂商可在此扩展
        return Map.of("city", city, "today", Map.of("text","N/A"));
    }
}