package io.sxw.chat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.sxw.chat.dto.SessionCreateDTO;
import io.sxw.chat.entity.Conversation;
import io.sxw.chat.mapper.ConversationMapper;
import io.sxw.chat.vo.ConversationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话服务类
 *
 * @author mqxu
 */
@Service
@RequiredArgsConstructor
public class ConversationService extends ServiceImpl<ConversationMapper, Conversation> {

    private final ConversationMapper conversationMapper;

    /**
     * 创建会话
     */
    public Conversation createConversation(SessionCreateDTO request, Long userId) {
        Conversation conversation = new Conversation();
        conversation.setTitle(request.getTitle()!=null?request.getTitle():"新会话");
        conversation.setUserId(userId);
        conversation.setModelName(request.getModel()!=null?request.getModel():"qwen-plus");
        conversation.setStatus(0);
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setDeleted(0);
        conversationMapper.insert(conversation);
        return conversation;
    }

    /**
     * 获取用户会话列表
     */
    public List<ConversationVO> getUserConversation(Long userId) {
        List<Conversation> conversations = conversationMapper.selectByUserId(userId);
        return conversations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取会话详情
     */
    public Conversation getConversationById(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getId, conversationId)
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0)
        );

        if (conversation == null) {
            throw new RuntimeException("会话不存在");
        }

        return conversation;
    }

    /**
     * 删除会话（逻辑删除）
     */
    public void deleteConversation(Long conversationId, Long userId) {
        // 使用 UpdateWrapper 进行条件删除
        int updateCount = conversationMapper.update(null,
                new LambdaUpdateWrapper<Conversation>()
                        .set(Conversation::getDeleted, 1) // 显式设置 deleted=1
                        .eq(Conversation::getId, conversationId)
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0) // 确保之前未删除
        );

        if (updateCount == 0) {
            throw new RuntimeException("会话不存在或无权操作");
        }
    }

    /**
     * 归档会话
     */
    public void archiveConversation(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getId, conversationId)
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0)
        );

        if (conversation == null) {
            throw new RuntimeException("会话不存在");
        }

        conversation.setStatus(1); // 设置状态为已归档
        conversationMapper.updateById(conversation);
    }

    /**
     * 置顶/取消置顶会话
     */
    public void pinConversation(Long conversationId, Long userId, boolean isPinned) {
        Conversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getId, conversationId)
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0)
        );

        if (conversation == null) {
            throw new RuntimeException("会话不存在");
        }

        conversation.setPinned(isPinned ? 1 : 0);
        if (isPinned) {
            conversation.setPinnedTime(LocalDateTime.now());
        } else {
            conversation.setPinnedTime(null);
        }
        conversationMapper.updateById(conversation);
    }

    /**
     * 重命名会话
     */
    public void renameConversation(Long conversationId, Long userId, String newTitle) {
        Conversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getId, conversationId)
                        .eq(Conversation::getUserId, userId)
                        .eq(Conversation::getDeleted, 0)
        );

        if (conversation == null) {
            throw new RuntimeException("会话不存在");
        }

        conversation.setTitle(newTitle);
        conversationMapper.updateById(conversation);
    }

    /**
     * 将Conversation转换为ConversationVO
     */
    private ConversationVO convertToResponse(Conversation conversation) {
        return new ConversationVO(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getModelName(),
                conversation.getStatus(),
                conversation.getLastMessageId(),
                conversation.getLastMessagePreview(),
                conversation.getLastActivityTime(),
                conversation.getCreateTime(),
                conversation.getUpdateTime(),
                conversation.getPinned() == null ? 0 : conversation.getPinned()
        );
    }
}