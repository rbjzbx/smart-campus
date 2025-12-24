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
@TableName("sc_message")
public class ChatMessage {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "conversation_id")
    private Long conversationId;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "message_type")
    private String messageType;

    @TableField(value = "role")
    private String role;

    @TableField(value = "content")
    private String content;

    @TableField(value = "thinking_content")
    private String thinkingContent;

    @TableField(value = "model_name")
    private String modelName;

    @TableField(value = "model_params")
    private String modelParams;

    @TableField(value = "prompt_tokens")
    private Integer promptTokens;

    @TableField(value = "completion_tokens")
    private Integer completionTokens;

    @TableField(value = "total_tokens")
    private Integer totalTokens;

    @TableField(value = "has_thinking")
    private Integer hasThinking;

    @TableField(value = "has_web_search")
    private Integer hasWebSearch;

    @TableField(value = "is_context_message")
    private Boolean isContextMessage;

    @TableField(value = "reference_sources")
    private String referenceSources;

    @TableField(value = "status")
    private Integer status;

    @TableField(value = "error_message")
    private String errorMessage;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(value = "is_favorite")
    private Integer isFavorite;
}