package io.sxw.mcp.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.StringJoiner;


public class HttpHelper {
    private static final ObjectMapper M = new ObjectMapper();


    public static JsonNode getJson(String url, Map<String,String> query, Map<String,String> headers) {
        try {
            String q = toQuery(query);
            URL u = new URL(q.isEmpty()? url: url + (url.contains("?")?"&":"?") + q);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setRequestMethod("GET");
            if(headers!=null){ headers.forEach(conn::setRequestProperty); }
            conn.setConnectTimeout(6000); conn.setReadTimeout(8000);
            int code = conn.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(code>=200&&code<300? conn.getInputStream(): conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line; while((line=br.readLine())!=null) sb.append(line);
            br.close();
            return M.readTree(sb.toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private static String toQuery(Map<String,String> m){
        if(m==null||m.isEmpty()) return "";
        StringJoiner sj = new StringJoiner("&");
        m.forEach((k,v)-> sj.add(URLEncoder.encode(k, StandardCharsets.UTF_8)+"="+URLEncoder.encode(v, StandardCharsets.UTF_8)));
        return sj.toString();
    }
}