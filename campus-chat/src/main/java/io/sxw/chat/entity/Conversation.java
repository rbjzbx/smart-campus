package io.sxw.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sc_conversation")
public class Conversation {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "title")
    private String title;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "model_name")
    private String modelName;

    @TableField(value = "message_count")
    private Integer messageCount;

    @TableField(value = "token_count")
    private Integer tokenCount;

    @TableField(value = "status")
    private Integer status;

    @TableField(value = "last_message_id")
    private Long lastMessageId;

    @TableField(value = "last_message_preview")
    private String lastMessagePreview;

    @TableField(value = "last_activity_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastActivityTime;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(value = "pinned")
    private Integer pinned;

    @TableField(value = "pinned_time")
    private LocalDateTime pinnedTime;

    @TableField(value = "deleted")
    @TableLogic
    private Integer deleted;
}