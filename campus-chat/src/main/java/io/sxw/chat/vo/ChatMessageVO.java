package io.sxw.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageVO {
    // 与 ChatMessage 对应的属性
    private Long id;
    private Long conversationId;
    private String content;
    private String modelName;
    private String role;
    private Integer status;
    private Integer hasThinking;
    private String thinkingContent;
    private Integer hasWebSearch;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 构造函数，接收 ChatMessage 的属性并初始化
    public ChatMessageVO(Long id, Long conversationId, String content, String modelName, String role, Integer status, Integer hasThinking, String thinkingContent, Integer hasWebSearch, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.conversationId = conversationId;
        this.content = content;
        this.modelName = modelName;
        this.role = role;
        this.status = status;
        this.hasThinking = hasThinking;
        this.thinkingContent = thinkingContent;
        this.hasWebSearch = hasWebSearch;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }
}