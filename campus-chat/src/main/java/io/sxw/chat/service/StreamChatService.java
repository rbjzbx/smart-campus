package io.sxw.chat.service;

import com.alibaba.cloud.ai.agent.studio.loader.AgentLoader;
import com.alibaba.cloud.ai.dashscope.audio.DashScopeAudioTranscriptionOptions;
import com.alibaba.cloud.ai.dashscope.audio.transcription.AudioTranscriptionModel;
import com.alibaba.cloud.ai.dashscope.spec.DashScopeModel;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.BaseAgent;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.LlmRoutingAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.store.stores.MemoryStore;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import io.sxw.auth.service.CommonService;
import io.sxw.auth.vo.FileUrlVO;
import io.sxw.chat.config.AgentStaticLoader;
import io.sxw.chat.dto.StreamChatRequest;
import io.sxw.chat.dto.StreamRequest;
import io.sxw.chat.entity.ChatMessage;
import io.sxw.chat.entity.Conversation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class StreamChatService {
    @jakarta.annotation.Resource(name = "routingAgent")
    private LlmRoutingAgent routingAgent;
    private final CommonService commonService;
    private final AudioTranscriptionModel transcriptionModel;
    private final AgentStaticLoader agentLoader;
    private final ConversationService conversationService;
    private final ChatMessageService chatMessageService;
    private final MemoryStore memoryStore;
    public StreamChatService(AgentStaticLoader agentLoader, CommonService commonService, AudioTranscriptionModel transcriptionModel,
                             ConversationService conversationService,
                             ChatMessageService chatMessageService, MemoryStore memoryStore) {
        this.agentLoader = agentLoader;
        this.commonService = commonService;
        this.transcriptionModel = transcriptionModel;
        this.conversationService = conversationService;
        this.chatMessageService = chatMessageService;
        this.memoryStore = memoryStore;
    }
    private static final String SAMBERT_ZHICHU_V1 = DashScopeModel.AudioModel.SAMBERT_ZHICHU_V1.getValue();
    private static final String SAMBERT_ZHITING_V1 = DashScopeModel.AudioModel.SAMBERT_ZHITING_V1.getValue();
    private static final String PARAFORMER_V2 = DashScopeModel.AudioModel.PARAFORMER_V2.getValue();
    /**
     * 处理流式对话
     */
//    public Flux<String> streamChatFromText(StreamChatRequest request, Long userId) throws GraphRunnerException {
//        Conversation conversation = validateConversation(request.getConversationId(), userId);
//        ChatMessage userMessage = saveUserMessage(request, userId);
//        if (userMessage == null) {
//            return Flux.just("错误: 保存用户消息失败");
//        }
//        RunnableConfig config = RunnableConfig.builder()
//                .threadId(String.valueOf(conversation.getId()))
//                .addMetadata("user_id", userId)
//                .store(memoryStore)
//                .build();
//
//        AtomicReference<String> lastContent = new AtomicReference<>("");
//
//        return routingAgent.stream(request.getContent(), config)
//                .map(nodeOutput -> {
//                    String content = extractContentFromState(nodeOutput.state());
//                    if (content == null || content.equals(lastContent.get())) {
//                        return "";
//                    }
//                    String newContent = extractNewContent(lastContent.get(), content);
//                    lastContent.set(content);
//
//                    log.info("节点[{}] 新内容: {}", nodeOutput.node(), newContent);
//                    return newContent;
//                })
//                .filter(newContent -> newContent != null && !newContent.isBlank())
//                .doOnNext(newContent -> {
//                    ChatMessage assistantMessage = saveAssistantMessage(conversation, userMessage, newContent);
//                    updateLastMessagePreview(conversation, newContent, assistantMessage.getId());
//                })
//                .doOnComplete(() -> log.info("流式对话完成"))
//                .doOnError(error -> log.error("Agent流式处理错误", error));
//    }

    public Flux<String> streamChatFromText(StreamChatRequest request, Long userId)
            throws GraphRunnerException {

        Conversation conversation = validateConversation(request.getConversationId(), userId);
        ChatMessage userMessage = saveUserMessage(request, userId);
        if (userMessage == null) {
            return Flux.just("错误: 保存用户消息失败");
        }

        RunnableConfig config = RunnableConfig.builder()
                .threadId(String.valueOf(conversation.getId()))
                .addMetadata("user_id", userId)
                .store(memoryStore)
                .build();

        StringBuilder fullContent = new StringBuilder();

        return routingAgent.stream(request.getContent(), config)
                .filter(StreamingOutput.class::isInstance)
                .cast(StreamingOutput.class)
                .filter(so -> "model".equals(so.node()))
                .<String>handle((so, sink) -> {
                    String chunk = so.chunk();
                    if (chunk != null && !chunk.isBlank()) {
                        fullContent.append(chunk);
                        sink.next(chunk);
                    }
                })
                .doOnComplete(() -> {
                    String newContent = fullContent.toString();
                    if (!newContent.isBlank()) {
                        ChatMessage assistantMessage =
                                saveAssistantMessage(conversation, userMessage, newContent);
                        updateLastMessagePreview(
                                conversation,
                                newContent,
                                assistantMessage.getId()
                        );
                    }
                });
    }




    public Flux<String> streamChatFromAudio(MultipartFile file,
                                            Long conversationId,
                                            Long userId,
                                            String model) throws GraphRunnerException {

        // 1) 音频转写成文本（你现有的 upload->oss->transcriptionModel.call）
        String text = speechToText(file, model);

        // 2) 构造同一个 StreamChatRequest，复用 streamChat（保存逻辑一致）
        StreamChatRequest req = new StreamChatRequest();
        req.setConversationId(conversationId);
        req.setContent(text);

        // 3) 统一走文本入口（同样 saveUserMessage / saveAssistantMessage）
        return streamChatFromText(req, userId);
    }
    /**
     * 音频文件转文字：
     * 1. 上传 OSS
     * 2. 使用 OSS URL 构造 Resource
     * 3. 调用转写模型
     */
    public String speechToText(MultipartFile file, String model) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("文件不能为空");
            }

            /* 1. 上传 OSS */
            FileUrlVO fileUrlVO = commonService.upload(file);
            String audioUrl = fileUrlVO.getFileUrl();
            log.info("音频已上传至 OSS: {}", audioUrl);

            /* 2. 用 OSS 地址构造 Resource */
            Resource resource = new DefaultResourceLoader()
                    .getResource(audioUrl);

            /* 3. 调用转写模型 */
            AudioTranscriptionResponse response =
                    transcriptionModel.call(
                            new AudioTranscriptionPrompt(
                                    resource,
                                    DashScopeAudioTranscriptionOptions.builder()
                                            .withModel(model != null ? model : PARAFORMER_V2)
                                            .build()
                            )
                    );

            String result = response.getResult().getOutput();
            if (result == null || result.isBlank()) {
                throw new RuntimeException("转写结果为空");
            }

            return result;

        } catch (Exception e) {
            log.error("音频转文字失败", e);
            throw new RuntimeException("音频转文字失败: " + e.getMessage(), e);
        }
    }
    // 辅助方法
    private Conversation validateConversation(Long conversationId, Long userId) {
        Conversation conversation = conversationService.getById(conversationId);
        if (conversation == null) {
            throw new IllegalArgumentException("会话不存在");
        }
        if (!conversation.getUserId().equals(userId)) {
            throw new SecurityException("无权限访问此会话");
        }
        return conversation;
    }

    private ChatMessage saveUserMessage(StreamChatRequest request, Long userId) {
        try {
            ChatMessage userMessage = ChatMessage.builder()
                    .conversationId(request.getConversationId())
                    .userId(userId)
                    .role("user")
                    .content(request.getContent())
                    .modelName(request.getModelName())
                    .messageType("text")
                    .status(1)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            return chatMessageService.saveMessage(userMessage);
        } catch (Exception e) {
            return null;
        }
    }

    private ChatMessage saveAssistantMessage(Conversation conversation, ChatMessage userMessage, String content) {
        try
        {

            ChatMessage assistantMessage = ChatMessage.builder()
                    .conversationId(conversation.getId())
                    .userId(userMessage != null ? userMessage.getUserId() : null)
                    .role("assistant")
                    .content(content)
                    .modelName("qwen-turbo")
                    .messageType("text")
                    .status(1)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

          return   chatMessageService.saveMessage(assistantMessage);
        } catch (Exception e) {
            return null;
        }

    }

    private void updateLastMessagePreview(Conversation conversation, String content,Long assistantMessageId) {
        try {
            String preview = content.length() > 100 ?
                    content.substring(0, 100) + "..." : content;

            Conversation update = new Conversation();
            update.setId(conversation.getId());
            update.setLastMessageId(assistantMessageId);
            update.setLastMessagePreview(preview);
            update.setLastActivityTime(LocalDateTime.now());
            update.setUpdateTime(LocalDateTime.now());

            conversationService.updateById(update);
        } catch (Exception e) {
            // 忽略更新错误
        }
    }
}