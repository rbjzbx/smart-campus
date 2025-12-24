package io.sxw.chat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.sxw.chat.dto.SessionCreateDTO;
import io.sxw.chat.entity.Conversation;
import io.sxw.chat.service.ConversationService;
import io.sxw.chat.vo.ConversationVO;
import io.sxw.common.api.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 会话控制器：处理会话相关的HTTP请求
 *
 * @author mqxu
 */
@Slf4j
@Tag(name = "会话管理", description = "会话相关的接口，包括创建、查询、删除、归档等")
@RestController
@RequestMapping("/ai")
public class ConversationController {

    private final ConversationService conversationService;

    @Autowired
    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /**
     * 创建新会话
     * @param request 会话创建请求
     * @param userId 用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @PostMapping
    @Operation(
            summary = "创建新会话",
            description = "根据请求参数创建一个新的会话，返回会话的基本信息"
    )
    public R<Conversation> createSession(
            @RequestBody @Valid SessionCreateDTO request,
            @RequestAttribute Long userId) {
        try {
            Conversation response = conversationService.createConversation(request, userId);
            return R.ok(response);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 获取用户的所有会话列表
     * @param userId 用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @GetMapping
    @Operation(
            summary = "获取用户会话列表",
            description = "查询当前用户的所有会话，返回会话列表"
    )
    public R<List<ConversationVO>> getUserConversations(@RequestAttribute Long userId) {
            List<ConversationVO> conversations = conversationService.getUserConversation(userId);
            return R.ok(conversations);
    }

    /**
     * 获取会话详情
     * @param conversationId 会话ID
     * @param userId 用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @GetMapping("/{conversationId}")
    @Operation(
            summary = "获取会话详情",
            description = "根据会话ID查询会话的详细信息，返回会话的完整数据"
    )
    public R<Conversation> getConversationDetail(
            @PathVariable Long conversationId,
            @RequestAttribute Long userId) {
        try {
            Conversation conversation = conversationService.getConversationById(conversationId, userId);
            return R.ok(conversation);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("获取会话详情失败");
        }
    }

    /**
     * 删除会话（逻辑删除）
     * @param conversationId 会话ID
     * @param userId 用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @DeleteMapping("/{conversationId}")
    @Operation(
            summary = "删除会话",
            description = "逻辑删除指定会话（标记为已删除，而非物理删除）"
    )
    public R<String> deleteSession(
            @PathVariable Long conversationId,
            @RequestAttribute Long userId) {
        try {
            conversationService.deleteConversation(conversationId, userId);
            return R.ok("success");
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("删除会话失败");
        }
    }

    /**
     * 归档会话
     * @param conversationId 会话ID
     * @param userId 用户ID（从Token中解析）
     * @return 统一响应结果
     */
    @PostMapping("/{conversationId}/archive")
    @Operation(
            summary = "归档会话",
            description = "将指定会话标记为已归档（或取消归档，根据业务逻辑）"
    )
    public R<String> archiveSession(
            @PathVariable Long conversationId,
            @RequestAttribute Long userId) {
        try {
            conversationService.archiveConversation(conversationId, userId);
            return R.ok("success");
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("归档会话失败");
        }
    }

    /**
     * 置顶/取消置顶会话
     * @param conversationId 会话ID
     * @param isPinned 是否置顶
     * @param userId 用户ID
     * @return 统一响应结果
     */
    @PostMapping("/{conversationId}/pin")
    @Operation(summary = "置顶/取消置顶会话", description = "设置会话的置顶状态")
    public R<String> pinSession(
            @PathVariable Long conversationId,
            @RequestParam Boolean isPinned,
            @RequestAttribute Long userId) {
        try {
            conversationService.pinConversation(conversationId, userId, isPinned);
            return R.ok("success");
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("操作失败");
        }
    }

    /**
     * 重命名会话
     * @param conversationId 会话ID
     * @param newTitle 新标题
     * @param userId 用户ID
     * @return 统一响应结果
     */
    @PostMapping("/{conversationId}/rename")
    @Operation(summary = "重命名会话", description = "修改会话标题")
    public R<String> renameSession(
            @PathVariable Long conversationId,
            @RequestParam String newTitle,
            @RequestAttribute Long userId) {
        try {
            conversationService.renameConversation(conversationId, userId, newTitle);
            return R.ok("success");
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("操作失败");
        }
    }

}