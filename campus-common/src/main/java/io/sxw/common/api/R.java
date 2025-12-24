package io.sxw.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class R<T> {
    private int code; // 0=ok
    private String message;
    private T data;
    public static <T> R<T> ok(T d){ return new R<>(0, "ok", d);}
    public static <T> R<T> fail(String m){ return new R<>(-1, m, null);}
}