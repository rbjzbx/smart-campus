package io.sxw.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationVO {
    private Long id;
    private String title;
    private String modelName;
    private Integer status;
    private Long lastMessageId;
    private String lastMessagePreview;
    private LocalDateTime lastActivityTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer pinned;

    public ConversationVO(Long id, String title, String modelName, Integer status, Long lastMessageId, String lastMessagePreview, LocalDateTime lastActivityTime, LocalDateTime createTime, LocalDateTime updateTime, Integer pinned) {

        this.id = id;
        this.title = title;
        this.modelName = modelName;
        this.status = status;
        this.lastMessageId = lastMessageId;
        this.lastMessagePreview = lastMessagePreview;
        this.lastActivityTime = lastActivityTime;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.pinned = pinned;
    }
}