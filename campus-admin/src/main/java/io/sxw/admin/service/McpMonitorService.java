package io.sxw.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


import java.util.HashMap;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class McpMonitorService {
    private final StringRedisTemplate redis;


    /**
     * 读取 MCP 统计，key 约定：mcp:stat:{name}:count / :avgMs / :err
     * 若无数据，则返回0（兼容未接入计数的情况）。
     */
    public Map<String,Object> stat(String name){
        Map<String,Object> m = new HashMap<>();
        String p = "mcp:stat:"+name+":";
        m.put("count", parse(redis.opsForValue().get(p+"count")));
        m.put("avgMs", parse(redis.opsForValue().get(p+"avgMs")));
        m.put("err", parse(redis.opsForValue().get(p+"err")));
        return m;
    }
    private long parse(String s){ try{ return s==null?0:Long.parseLong(s);}catch(Exception e){return 0;} }
}