package io.sxw.mcp.mcp;

import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class McpRegistry {
    private final Map<String, McpService> map = new HashMap<>();
    public McpRegistry(List<McpService> list){
        list.forEach(s -> map.put(s.name(), s));
    }
    public McpService get(String n){ return map.get(n); }
    public Map<String, Object> meta(){
        Map<String,Object> m = new HashMap<>();
        for(var e: map.entrySet()) m.put(e.getKey(), Map.of("impl", e.getValue().getClass().getSimpleName()));
        return m;
    }
}