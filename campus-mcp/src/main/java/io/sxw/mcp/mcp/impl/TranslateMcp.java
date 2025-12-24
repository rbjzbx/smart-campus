package io.sxw.mcp.mcp.impl;

import io.sxw.mcp.mcp.McpService;
import io.sxw.mcp.util.HttpHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;


@Service
public class TranslateMcp implements McpService {
    @Value("${app.translate.vendor:mock}")
    private String vendor; // mock | baidu | youdao
    @Value("${app.translate.appId:}")
    private String appId;
    @Value("${app.translate.appKey:}")
    private String appKey;


    @Override public String name(){ return "translate"; }


    @Override
    public Map<String, Object> call(Map<String, Object> params) {
        String text = String.valueOf(params.getOrDefault("text", ""));
        String from = String.valueOf(params.getOrDefault("from", "auto"));
        String to = String.valueOf(params.getOrDefault("to", "zh"));


        if("mock".equalsIgnoreCase(vendor) || appKey==null || appKey.isBlank()){
            return Map.of("src", text, "dst", "[译]"+text, "from", from, "to", to);
        }


        if("baidu".equalsIgnoreCase(vendor)){
// Baidu 翻译示例（签名：appid+q+salt+key MD5）
            String salt = String.valueOf(System.currentTimeMillis());
            String sign = md5(appId + text + salt + appKey);
            var j = HttpHelper.getJson("https://fanyi-api.baidu.com/api/trans/vip/translate",
                    java.util.Map.of("q", text, "from", from, "to", to, "appid", appId, "salt", salt, "sign", sign), null);
            var trans = j.path("trans_result");
            String dst = trans.isArray() && trans.size()>0? trans.get(0).path("dst").asText(): text;
            return Map.of("src", text, "dst", dst, "from", from, "to", to);
        }


// Youdao 等其它厂商可按其签名规则扩展
        return Map.of("src", text, "dst", text, "from", from, "to", to);
    }


    private static String md5(String s){
        try{
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        }catch(Exception e){ throw new RuntimeException(e);} }
}