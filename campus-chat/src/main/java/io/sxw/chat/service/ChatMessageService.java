package io.sxw.chat.service;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.sxw.chat.entity.ChatMessage;
import io.sxw.chat.mapper.ChatMessageMapper;
import io.sxw.chat.vo.ChatMessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息服务类
 *
 * @author mqxu
 */
@Service
@RequiredArgsConstructor
public class ChatMessageService extends ServiceImpl<ChatMessageMapper, ChatMessage> {

    private final ChatMessageMapper messageMapper;

    /**
     * 保存消息并返回ChatMessage对象
     */
    public ChatMessage saveMessage(ChatMessage message) {
        if (message.getId() == null) {
            // 新增消息
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());
            boolean success = save(message);
            return success ? message : null;
        } else {
            // 更新消息
            message.setUpdateTime(LocalDateTime.now());
            boolean success = updateById(message);
            return success ? message : null;
        }
    }

    /**
     * 获取会话的最近消息
     */
    public List<ChatMessageVO> getRecentMessages(Long conversationId, int limit, Long userId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getConversationId, conversationId)
                .eq(ChatMessage::getUserId, userId)
                .orderByDesc(ChatMessage::getCreateTime)
                .last("LIMIT " + limit);
        List<ChatMessage> chatMessages = list(queryWrapper);

        // 转换为 ChatMessageVO 列表
        return chatMessages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }


    /**
     * 获取会话消息历史
     */
    public List<ChatMessageVO> getConversationMessages(Long conversationId, Long userId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getConversationId, conversationId)
                .eq(ChatMessage::getUserId, userId)
                .orderByAsc(ChatMessage::getCreateTime);
        List<ChatMessage> chatMessages = list(queryWrapper);
        return chatMessages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    /**
     * 将ChatMessage转换为MessageResponse
     */
    private ChatMessageVO convertToResponse(ChatMessage message) {
        return new ChatMessageVO(
                message.getId(),
                message.getConversationId(),
                message.getContent(),
                message.getModelName(),
                message.getRole(),
                message.getStatus(),
                message.getHasThinking(),
                message.getThinkingContent(),
                message.getHasWebSearch(),
                message.getCreateTime(),
                message.getUpdateTime()
                );
    }
}