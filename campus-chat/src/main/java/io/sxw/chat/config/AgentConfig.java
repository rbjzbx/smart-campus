package io.sxw.chat.config;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.LlmRoutingAgent;
import com.alibaba.cloud.ai.graph.agent.hook.HookPosition;
import com.alibaba.cloud.ai.graph.agent.hook.ModelHook;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.store.StoreItem;
import com.alibaba.cloud.ai.graph.store.stores.MemoryStore;
import io.sxw.chat.tools.impl.*;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Configuration
public class AgentConfig {
    private final ChatModel chatModel;

    public AgentConfig(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @Bean
    public ModelHook memoryHook() {
        return new ModelHook() {
            @Override
            public String getName() {
                return "memoryHook";
            }

            @Override
            public HookPosition[] getHookPositions() {
                return new HookPosition[]{HookPosition.BEFORE_MODEL, HookPosition.AFTER_MODEL};
            }

            @Override
            public CompletableFuture<Map<String, Object>> beforeModel(OverAllState state, RunnableConfig config) {
                try {
                    String userId = (String) config.metadata("user_id").orElse(null);
                    if (userId == null) {
                        return CompletableFuture.completedFuture(Map.of());
                    }

                    MemoryStore store = (MemoryStore) config.store();
                    if (store == null) {
                        return CompletableFuture.completedFuture(Map.of());
                    }

                    // 1. 读取用户档案
                    String userContext = loadUserProfile(store, userId);

                    // 2. 读取对话历史
                    String conversationHistory = loadConversationHistory(store, userId, String.valueOf(config.threadId()));

                    // 3. 增强系统消息
                    return enhanceSystemMessage(state, userContext, conversationHistory);

                } catch (Exception e) {
                    return CompletableFuture.completedFuture(Map.of());
                }
            }

            @Override
            public CompletableFuture<Map<String, Object>> afterModel(OverAllState state, RunnableConfig config) {
                try {
                    String userId = (String) config.metadata("user_id").orElse(null);
                    if (userId == null) {
                        return CompletableFuture.completedFuture(Map.of());
                    }

                    MemoryStore store = (MemoryStore) config.store();
                    if (store == null) {
                        return CompletableFuture.completedFuture(Map.of());
                    }

                    // 保存对话历史
                    saveConversationHistory(store, userId, String.valueOf(config.threadId()), state);

                    return CompletableFuture.completedFuture(Map.of());

                } catch (Exception e) {
                    return CompletableFuture.completedFuture(Map.of());
                }
            }

            /**
             * 加载用户档案
             */
            private String loadUserProfile(MemoryStore store, String userId) {
                try {
                    Optional<StoreItem> item = store.getItem(List.of("user_profiles"), userId);
                    if (item.isEmpty()) {
                        // 如果用户档案不存在，创建默认档案
                        createDefaultUserProfile(store, userId);
                        return "新用户";
                    }

                    Map<String, Object> profile = item.get().getValue();
                    return String.format("用户档案：姓名=%s, 年龄=%s, 邮箱=%s, 偏好=%s",
                            profile.getOrDefault("name", "未知"),
                            profile.getOrDefault("age", "未知"),
                            profile.getOrDefault("email", "未知"),
                            profile.getOrDefault("preferences", "无"));

                } catch (Exception e) {
                    return "用户档案加载失败";
                }
            }

            /**
             * 创建默认用户档案
             */
            private void createDefaultUserProfile(MemoryStore store, String userId) {
                try {
                    Map<String, Object> defaultProfile = new HashMap<>();
                    defaultProfile.put("name", "用户" + userId);
                    defaultProfile.put("age", "未知");
                    defaultProfile.put("email", "未知");
                    defaultProfile.put("preferences", new ArrayList<>());
                    defaultProfile.put("created_at", System.currentTimeMillis());
                    defaultProfile.put("conversation_count", 0);

                    StoreItem profileItem = StoreItem.of(List.of("user_profiles"), userId, defaultProfile);
                    store.putItem(profileItem);

                } catch (Exception e) {
                    // 忽略创建失败
                }
            }

            /**
             * 加载对话历史
             */
            private String loadConversationHistory(MemoryStore store, String userId, String threadId) {
                try {
                    // 加载最近几次对话
                    Optional<StoreItem> historyItem = store.getItem(List.of("conversation_history", userId), "recent");
                    if (historyItem.isEmpty()) {
                        return "无对话历史";
                    }

                    Map<String, Object> history = historyItem.get().getValue();
                    @SuppressWarnings("unchecked")
                    List<Map<String, String>> recentConversations =
                            (List<Map<String, String>>) history.getOrDefault("recent", new ArrayList<>());

                    if (recentConversations.isEmpty()) {
                        return "无最近对话";
                    }

                    StringBuilder historyBuilder = new StringBuilder("最近对话：\n");
                    for (int i = 0; i < Math.min(recentConversations.size(), 3); i++) {
                        Map<String, String> conv = recentConversations.get(i);
                        historyBuilder.append(String.format("- %s: %s\n",
                                conv.getOrDefault("time", "未知时间"),
                                conv.getOrDefault("summary", "无摘要")));
                    }

                    return historyBuilder.toString();

                } catch (Exception e) {
                    return "对话历史加载失败";
                }
            }

            /**
             * 增强系统消息
             */
            private CompletableFuture<Map<String, Object>> enhanceSystemMessage(
                    OverAllState state, String userContext, String conversationHistory) {

                List<Message> messages = (List<Message>) state.value("messages").orElse(new ArrayList<>());

                String enhancedText = buildEnhancedSystemMessage(userContext, conversationHistory);

                // 1. 找到第一个非系统消息的位置
                int firstNonSystemIndex = -1;
                for (int i = 0; i < messages.size(); i++) {
                    if (!(messages.get(i) instanceof SystemMessage)) {
                        firstNonSystemIndex = i;
                        break;
                    }
                }

                List<Message> filteredMessages;
                if (firstNonSystemIndex == -1) {
                    // 所有消息都是系统消息
                    filteredMessages = new ArrayList<>();
                } else {
                    // 保留第一个非系统消息及其之后的所有消息
                    filteredMessages = new ArrayList<>(messages.subList(firstNonSystemIndex, messages.size()));
                }

                // 2. 移除所有其他系统消息
                filteredMessages.removeIf(msg -> msg instanceof SystemMessage);

                // 3. 在开头添加我们的系统消息
                filteredMessages.add(0, new SystemMessage(enhancedText));

                return CompletableFuture.completedFuture(Map.of("messages", filteredMessages));
            }

            /**
             * 构建增强的系统消息
             */
            private String buildEnhancedSystemMessage(String userContext, String conversationHistory) {
                StringBuilder sb = new StringBuilder();
                sb.append("你是一个有帮助的助手。请根据以下上下文信息提供个性化的回答。\n\n");

                if (!userContext.equals("新用户")) {
                    sb.append(userContext).append("\n\n");
                }

                if (!conversationHistory.equals("无对话历史")) {
                    sb.append(conversationHistory).append("\n\n");
                }

                sb.append("请根据以上信息提供个性化的回答。");
                return sb.toString();
            }

            /**
             * 保存对话历史
             */
            private void saveConversationHistory(MemoryStore store, String userId, String threadId, OverAllState state) {
                try {
                    // 1. 提取当前对话内容
                    String conversationSummary = extractConversationSummary(state);

                    // 2. 更新用户对话计数
                    updateUserConversationCount(store, userId);

                    // 3. 保存当前对话
                    saveCurrentConversation(store, userId, threadId, conversationSummary);

                    // 4. 更新最近对话历史
                    updateRecentConversations(store, userId, threadId, conversationSummary);

                } catch (Exception e) {
                    // 忽略保存失败
                }
            }

            /**
             * 提取对话摘要
             */
            private String extractConversationSummary(OverAllState state) {
                try {
                    @SuppressWarnings("unchecked")
                    List<Message> messages = (List<Message>) state.value("messages").orElse(new ArrayList<>());

                    // 提取最后几条消息作为摘要
                    List<Message> lastMessages = messages.subList(Math.max(0, messages.size() - 4), messages.size());

                    StringBuilder summary = new StringBuilder();
                    for (Message message : lastMessages) {
                        if (message instanceof UserMessage) {
                            summary.append("用户: ").append(((UserMessage) message).getText()).append("; ");
                        } else if (message instanceof AssistantMessage) {
                            String text = ((AssistantMessage) message).getText();
                            if (text != null) {
                                summary.append("助手: ").append(text.length() > 100 ?
                                        text.substring(0, 100) + "..." : text).append("; ");
                            }
                        }
                    }

                    return summary.toString();

                } catch (Exception e) {
                    return "对话摘要提取失败";
                }
            }

            /**
             * 更新用户对话计数
             */
            private void updateUserConversationCount(MemoryStore store, String userId) {
                try {
                    Optional<StoreItem> profileItem = store.getItem(List.of("user_profiles"), userId);
                    if (profileItem.isPresent()) {
                        Map<String, Object> profile = profileItem.get().getValue();
                        int currentCount = (int) profile.getOrDefault("conversation_count", 0);
                        profile.put("conversation_count", currentCount + 1);
                        profile.put("last_conversation_time", System.currentTimeMillis());

                        StoreItem updatedItem = StoreItem.of(List.of("user_profiles"), userId, profile);
                        store.putItem(updatedItem);
                    }
                } catch (Exception e) {
                    // 忽略更新失败
                }
            }

            /**
             * 保存当前对话
             */
            private void saveCurrentConversation(MemoryStore store, String userId, String threadId, String summary) {
                try {
                    Map<String, Object> conversation = new HashMap<>();
                    conversation.put("user_id", userId);
                    conversation.put("thread_id", threadId);
                    conversation.put("summary", summary);
                    conversation.put("timestamp", System.currentTimeMillis());

                    StoreItem conversationItem = StoreItem.of(
                            List.of("conversations", userId),
                            threadId,
                            conversation
                    );
                    store.putItem(conversationItem);

                } catch (Exception e) {
                    // 忽略保存失败
                }
            }

            /**
             * 更新最近对话历史
             */
            private void updateRecentConversations(MemoryStore store, String userId, String threadId, String summary) {
                try {
                    Optional<StoreItem> historyItem = store.getItem(List.of("conversation_history", userId), "recent");
                    List<Map<String, String>> recentConversations = new ArrayList<>();

                    if (historyItem.isPresent()) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> history = historyItem.get().getValue();
                        @SuppressWarnings("unchecked")
                        List<Map<String, String>> existing =
                                (List<Map<String, String>>) history.getOrDefault("recent", new ArrayList<>());
                        recentConversations.addAll(existing);
                    }

                    // 添加新对话（限制最近10条）
                    Map<String, String> newConversation = new HashMap<>();
                    newConversation.put("thread_id", threadId);
                    newConversation.put("summary", summary);
                    newConversation.put("time", new Date().toString());

                    recentConversations.add(0, newConversation);
                    if (recentConversations.size() > 10) {
                        recentConversations = recentConversations.subList(0, 10);
                    }

                    Map<String, Object> historyData = new HashMap<>();
                    historyData.put("recent", recentConversations);
                    historyData.put("last_updated", System.currentTimeMillis());

                    StoreItem updatedHistory = StoreItem.of(
                            List.of("conversation_history", userId),
                            "recent",
                            historyData
                    );
                    store.putItem(updatedHistory);

                } catch (Exception e) {
                    // 忽略更新失败
                }
            }
        };
    }

    @Bean("memoryAgent")
    public ReactAgent memoryAgent(ChatModel chatModel, ModelHook memoryHook) {
        return ReactAgent.builder()
                .name("memory_agent")
                .description("你是正常聊天问答AI，具备对话记忆能力")
                .model(chatModel)
                .hooks(memoryHook)
                .saver(new MemorySaver())
                .build();
    }

    @Bean("toolAgent")
    public ReactAgent toolAgent(ChatModel chatModel, ModelHook memoryHook) {
        ToolCallback weatherTool = new WeatherTool().toolCallback();
        ToolCallback timeTool = new TimeTool().toolCallback();
        ToolCallback courseQueryTool = new CourseQueryTool().toolCallback();  // 假设 CourseQueryTool 也是实现了 ToolCallback
        ToolCallback gradeQueryTool = new GradeQueryTool().toolCallback();    // 同上
        ToolCallback campusNavigationTool = new CampusNavigationTool().toolCallback();  // 同上
        ToolCallback activityNotificationTool = new ActivityNotificationTool().toolCallback(); // 同上
        ToolCallback libraryServiceTool = new LibraryServiceTool().toolCallback();   // 同上
        ToolCallback diningInfoTool = new DiningInfoTool().toolCallback();  // 同上
        ToolCallback campusKnowledgeTool = new CampusKnowledgeTool().toolCallback(); // 同上

        return ReactAgent.builder()
                .name("tool_agent")
                .description("你是工具调用AI")
                .model(chatModel)
                .hooks(memoryHook)          // ✅ 让它也接入同一套记忆
                .saver(new MemorySaver())   // ✅ 可选：按你们框架的记忆方案
                .tools(weatherTool, timeTool,courseQueryTool,gradeQueryTool,campusNavigationTool,activityNotificationTool,libraryServiceTool,diningInfoTool,campusKnowledgeTool)
                .build();
    }

    /**
     * 路由 Agent：根据用户意图在 memory_agent / tool_agent 之间选择
     */
    @Bean("routingAgent")
    public LlmRoutingAgent routingAgent(ChatModel chatModel,
                                        ReactAgent memoryAgent,
                                        ReactAgent toolAgent) throws GraphStateException {
        return LlmRoutingAgent.builder()
                .name("chat_routing_agent")
                .description("根据用户需求路由到：记忆聊天 or 工具查询（时间/天气）")
                .model(chatModel)
                .subAgents(List.of(memoryAgent, toolAgent))
                .build();
    }
    /**
     * 初始化记忆存储（可选）
     */
    @Bean
    public MemoryStore memoryStore() {
        MemoryStore memoryStore = new MemoryStore();
        // 可以在这里初始化一些示例数据
        initializeSampleData(memoryStore);
        return memoryStore;
    }

    private void initializeSampleData(MemoryStore memoryStore) {
        try {
            // 示例用户档案
            Map<String, Object> sampleProfile = new HashMap<>();
            sampleProfile.put("name", "示例用户");
            sampleProfile.put("age", "30");
            sampleProfile.put("email", "user@example.com");
            sampleProfile.put("preferences", Arrays.asList("技术", "编程", "AI"));
            sampleProfile.put("created_at", System.currentTimeMillis());
            sampleProfile.put("conversation_count", 0);

            StoreItem profileItem = StoreItem.of(List.of("user_profiles"), "user_001", sampleProfile);
            memoryStore.putItem(profileItem);

        } catch (Exception e) {
            // 忽略初始化失败
        }
    }
}