package io.sxw.chat.controller;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.store.stores.MemoryStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.chat.dto.StreamChatRequest;
import io.sxw.chat.dto.StreamRequest;
import io.sxw.chat.service.ChatMessageService;
import io.sxw.chat.service.StreamChatService;
import io.sxw.chat.vo.ChatMessageVO;
import io.sxw.common.api.R;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import javax.validation.Valid;
import java.util.List;

/**
 * 消息控制器：处理消息相关的HTTP请求
 *
 * @author mqxu
 */
@Slf4j
@Tag(name = "消息管理", description = "聊天消息相关的接口，包括发送、查询、删除等操作")
@RestController
@RequestMapping("/ai")
public class ChatMessageController {
    private final ChatMessageService chatMessageService;
    private final StreamChatService streamChatService;

    @Autowired
    public ChatMessageController(ChatMessageService chatMessageService, StreamChatService streamChatService) {
        this.chatMessageService = chatMessageService;
        this.streamChatService = streamChatService;
    }
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(
            summary = "多agent流式对话",
            description = "多agent流式对话"
    )
    public Flux<String> streamChat(@Valid @RequestBody StreamChatRequest request,
                                   @RequestAttribute Long userId) throws GraphRunnerException {
        return streamChatService.streamChatFromText(request, userId);
    }

    @PostMapping(value = "/speech-chat/stream",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(
            summary = "音频流式对话",
            description = "可以输入音频"
    )
    public Flux<String> speechChatStream(@RequestParam("file") MultipartFile file,
                                         @RequestParam Long conversationId,
                                         @RequestParam(required = false) String model,
                                         @RequestAttribute Long userId) throws GraphRunnerException {
        return streamChatService.streamChatFromAudio(file, conversationId, userId, model);
    }
    /**
     * 获取会话消息历史
     *
     * @param conversationId 会话ID
     * @param userId    用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @GetMapping("/conversation/{conversationId}")
    @Operation(
            summary = "获取会话消息历史",
            description = "获取指定会话的所有消息历史记录"
    )
    public R<List<ChatMessageVO>> getSessionMessages(
            @PathVariable Long conversationId,
            @RequestAttribute Long userId) {
        try {
            List<ChatMessageVO> messages = chatMessageService.getConversationMessages(conversationId, userId);
            return R.ok(messages);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("获取消息历史失败");
        }
    }

    /**
     * 获取最新的N条消息
     *
     * @param conversationId 会话ID
     * @param limit     消息数量限制
     * @param userId    用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @GetMapping("/conversation/{conversationId}/recent")
    @Operation(
            summary = "获取最新消息",
            description = "获取指定会话的最新N条消息"
    )
    public R<List<ChatMessageVO>> getRecentMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestAttribute Long userId) {
        try {
            List<ChatMessageVO> allMessages = chatMessageService.getRecentMessages(conversationId,limit, userId);
            // 取最新的N条消息
            List<ChatMessageVO> recentMessages = allMessages.stream()
                    .sorted((m1, m2) -> m2.getCreateTime().compareTo(m1.getCreateTime()))
                    .limit(limit)
                    .toList();
            return R.ok(recentMessages);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("获取最新消息失败");
        }
    }
}