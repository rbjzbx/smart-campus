package io.sxw.chat.tools.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.sxw.chat.tools.Tool;
import io.sxw.chat.util.JacksonUtil;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.zip.GZIPInputStream;

@Service
public class WeatherTool implements Tool<WeatherTool.Request, String> {

    private static final String API_URL = "https://pv4nmtpqxa.re.qweatherapi.com/v7/weather/now";
    private static final String API_KEY = "1ce13f162581462989cc5e854b01ff2c";
    private static final Map<String, String> CITY_ID_MAP = Map.of(
            "北京", "101010100",
            "上海", "101020100",
            "广州", "101280101",
            "深圳", "101280601"
    );

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Override
    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getWeather", this)
                .description("Get current weather for a given city in China")
                .inputType(Request.class)
                .build();
    }

    @Override
    public String apply(Request request, ToolContext ctx) {
        System.out.println("apiUrl = " + API_URL);
        System.out.println("apiKey = " + API_KEY);
        System.out.println("=== WeatherTool.apply 被调用 ===");
        System.out.println("城市参数: " + request.city());

        String locationId = CITY_ID_MAP.getOrDefault(request.city(), request.city());
        String url = API_URL + "?location=" + locationId + "&key=" + API_KEY;

        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .header("Accept-Encoding", "gzip") // 保持gzip支持
                    .GET()
                    .build();

            // 使用字节数组接收响应
            HttpResponse<byte[]> resp = http.send(req, HttpResponse.BodyHandlers.ofByteArray());

            System.out.println("API响应状态: " + resp.statusCode());
            System.out.println("响应体长度: " + resp.body().length);

            String responseBody;

            // 检查是否为gzip压缩响应
            boolean isGzipped = resp.headers()
                    .firstValue("Content-Encoding")
                    .map(encoding -> encoding.contains("gzip"))
                    .orElse(false);

            if (isGzipped) {
                System.out.println("检测到gzip压缩响应，进行解压...");
                responseBody = decompressGzip(resp.body());
            } else {
                responseBody = new String(resp.body(), StandardCharsets.UTF_8);
            }

            System.out.println("解压后的响应体: " + responseBody);

            // 解析JSON响应
            Map<String, Object> body = JacksonUtil.toMap(responseBody);
            if (body != null && "200".equals(String.valueOf(body.get("code")))) {
                Map<String, Object> now = (Map<String, Object>) body.get("now");
                return String.format("%s 当前气温 %s℃，天气 %s，湿度 %s%%，风向 %s，风速 %s km/h",
                        request.city(), now.get("temp"), now.get("text"), now.get("humidity"),
                        now.get("windDir"), now.get("windSpeed"));
            } else {
                return "天气查询失败: " + (body != null ? body.get("message") : "未知错误");
            }
        } catch (Exception e) {
            System.out.println("天气查询异常: " + e.getMessage());
            e.printStackTrace();
            return getMockWeather(request.city());
        }
    }

    /**
     * 解压gzip压缩的数据
     */
    private String decompressGzip(byte[] compressedData) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressedData);
             GZIPInputStream gzipInputStream = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = gzipInputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }

            return baos.toString(StandardCharsets.UTF_8);
        }
    }


    private String getMockWeather(String city) {
        System.out.println("=== 使用模拟天气数据 ===");
        Map<String, String> mock = Map.of(
                "北京", "晴，25℃，湿度45%，东南风3级",
                "上海", "多云，23℃，湿度60%，东风2级",
                "广州", "阵雨，28℃，湿度75%，南风4级",
                "深圳", "晴转多云，30℃，湿度70%，西南风3级");
        return mock.getOrDefault(city, city + "：天气晴朗，25℃，湿度50%，微风");
    }

    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription("The city name to query weather for")
            String city) {}
}