package io.sxw.mcp.mcp.impl;

import io.sxw.mcp.mcp.McpService;
import io.sxw.mcp.util.HttpHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Map;


@Service
public class ExpressMcp implements McpService {
    @Value("${app.express.vendor:mock}")
    private String vendor; // mock | kuaidi100
    @Value("${app.express.key:}")
    private String key; // 真实 key


    @Override public String name(){ return "express"; }


    @Override
    public Map<String, Object> call(Map<String, Object> params) {
        String no = String.valueOf(params.getOrDefault("no", ""));
        String com = String.valueOf(params.getOrDefault("com", "auto"));


        if("mock".equalsIgnoreCase(vendor) || key==null || key.isBlank()){
            return Map.of(
                    "no", no,
                    "status", "已到达校内快递点",
                    "trace", List.of("已揽收", "干线运输中", "派件中", "已到驿站")
            );
        }


        if("kuaidi100".equalsIgnoreCase(vendor)){
// 仅给出基本结构；签名/公司编码/接口路径以官方文档为准
            var j = HttpHelper.getJson("https://api.kuaidi100.com/track/query",
                    java.util.Map.of("num", no, "key", key, "com", com), null);
            return java.util.Map.of("raw", j); // 交由前端或调用侧自行解析
        }


        return Map.of("no", no, "status", "N/A");
    }
}
