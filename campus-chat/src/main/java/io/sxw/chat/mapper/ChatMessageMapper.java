package io.sxw.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.sxw.chat.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 聊天消息Mapper接口
 * 作者：许莫淇
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /**
     * 根据会话ID查询消息列表（按创建时间升序）
     * @param conversationId 会话ID
     * @return 消息列表
     */
    @Select("SELECT * FROM sc_message " +
            "WHERE conversation_id = #{conversationId} AND deleted = 0 " +
            "ORDER BY create_time ASC")
    List<ChatMessage> selectByConversationId(Long conversationId);

    /**
     * 根据用户ID查询消息列表（按创建时间降序，限制条数）
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 消息列表
     */
    @Select("SELECT * FROM sc_message " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<ChatMessage> selectByUserId(Long userId, Integer limit);
}