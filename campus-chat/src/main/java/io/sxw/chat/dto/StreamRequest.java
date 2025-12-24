package io.sxw.chat.dto;

import lombok.Data;

@Data
public class StreamRequest {
    private String userId;
    private String msg;
}