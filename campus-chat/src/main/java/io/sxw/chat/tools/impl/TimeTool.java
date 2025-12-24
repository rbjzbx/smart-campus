package io.sxw.chat.tools.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import io.sxw.chat.tools.Tool;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class TimeTool implements Tool<TimeTool.Request, String> {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    @Override
    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getCityTime", this)
                .description("Get the current time for a specified city/time-zone")
                .inputType(Request.class)
                .build();
    }

    @Override
    public String apply(Request request, ToolContext ctx) {
        String zoneId = request.timeZoneId();
        ZoneId zid = ZoneId.of(zoneId);
        ZonedDateTime zdt = ZonedDateTime.now(zid);
        return String.format("当前时区 %s 的本地时间是 %s",
                zoneId, zdt.format(FORMATTER));
    }

    /**
     * 请求参数
     */
    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription("IANA 时区标识，例如 Asia/Shanghai、America/New_York")
            String timeZoneId) {}
}