package io.sxw.chat.controller;

import com.alibaba.cloud.ai.dashscope.agent.DashScopeAgent;
import com.alibaba.cloud.ai.dashscope.agent.DashScopeAgentOptions;
import com.alibaba.cloud.ai.dashscope.api.DashScopeAgentApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.chat.dto.RAGDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 控制器类，用于处理百炼平台智能体的流式请求。
 *
 * @author moqi
 */
@RestController
@RequestMapping("/ai")
@Slf4j
@Tag(name = "Rag会话")
public class BailianAgentStreamController {
    /**
     * 智能体实例，用于与 DashScope 平台交互。
     */
    private final DashScopeAgent agent;

    /**
     * 应用 ID，从配置文件中读取。
     */
    @Value("${spring.ai.dashscope.agent.app-id}")
    private String appId;

    /**
     * 构造方法，初始化 DashScopeAgent 实例并设置相关选项。
     *
     * @param dashscopeAgentApi DashScopeAgentApi 实例，用于与 DashScope 接口通信
     */

    public BailianAgentStreamController(DashScopeAgentApi dashscopeAgentApi) {
        // 初始化 agent，并启用增量输出和思考过程显示功能
        this.agent = new DashScopeAgent(dashscopeAgentApi,
                DashScopeAgentOptions.builder()
                        .withSessionId("currentSessionId")
                        .withIncrementalOutput(true)
                        .withHasThoughts(true)
                        .build());
    }

    /**
     * 处理流式聊天请求，接收用户消息并返回模型逐步生成的内容。
     *
     * @return 返回一个 Flux 流，其中每一项是模型逐步生成的文本内容
     */
    @CrossOrigin(
            origins = "*",
            allowedHeaders = "*",
            methods = {RequestMethod.POST},
            allowCredentials = "false"
    )
    @PostMapping(
            value = "/bailian/agent/stream",
            produces = "text/event-stream"
    )
    @Operation(
            summary = "政策Rag",
            description = "政策流式对话"
    )
    public Flux<ServerSentEvent<String>> stream(
            @RequestBody RAGDTO request
    ) {
        DashScopeAgentOptions options =
                DashScopeAgentOptions.builder()
                        .withAppId(appId)
                        .build();

        Prompt prompt = new Prompt(request.getMessage(), options);

        return agent.stream(prompt)
                .mapNotNull(response -> {
                    if (response == null || response.getResult() == null) {
                        return null;
                    }

                    AssistantMessage appOutput = response.getResult().getOutput();
                    String content = appOutput.getText();

                    if (content == null || content.isBlank()) {
                        return null;
                    }

                    // ✅ 核心：返回 SSE 帧
                    return ServerSentEvent.<String>builder()
                            .data(content)
                            .build();

                });
    }
}