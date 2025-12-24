package io.sxw.chat.util;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public final class JacksonUtil {
    private static final ObjectMapper M = new ObjectMapper();

    public static Map<String, Object> toMap(String json) {
        try {
            return M.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return null;
        }
    }
}