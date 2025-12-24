package io.sxw.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sc_user_conversation")
public class UserConversation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long conversationId;

    private Integer pinned; // 0-未置顶 1-置顶
    private LocalDateTime pinnedTime;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
