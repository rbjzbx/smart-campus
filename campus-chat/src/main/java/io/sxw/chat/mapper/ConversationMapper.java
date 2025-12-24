package io.sxw.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.sxw.chat.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


/**
 * 聊天会话 Mapper 接口
 * @author mxq
 */
@Mapper // 标记为 MyBatis 的 Mapper 接口
public interface ConversationMapper extends BaseMapper<Conversation> {

    /**
     * 根据用户ID查询会话列表
     * @param userId 用户ID
     * @return 该用户的会话列表（按更新时间倒序，且未删除的会话）
     */
    @Select("SELECT * FROM sc_conversation WHERE user_id = #{userId} AND deleted = 0 ORDER BY pinned DESC, pinned_time DESC, create_time DESC")
    List<Conversation> selectByUserId(Long userId);

    /**
     * 归档用户的所有会话（将用户的所有未删除会话的状态设为1，通常表示“已归档”）
     * @param userId 用户ID
     * @return 受影响的行数
     */
    @Update("UPDATE sc_conversation SET status = 1 WHERE user_id = #{userId} AND deleted = 0")
    int archiveAllByUserId(Long userId);
}