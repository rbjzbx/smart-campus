package io.sxw.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class ChatReq {
    private Long sessionId;
    private String title;

    @NotBlank(message = "消息内容不可为空")
    private String content;
}