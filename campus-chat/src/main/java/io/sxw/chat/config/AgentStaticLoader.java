package io.sxw.chat.config;


import com.alibaba.cloud.ai.agent.studio.loader.AgentLoader;
import com.alibaba.cloud.ai.graph.agent.BaseAgent;
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;


/**
 * Static Agent Loader for programmatically provided agents.
 *
 * <p>This loader takes a static list of pre-created agent instances and makes them available
 * through the AgentLoader interface. Perfect for cases where you already have agent instances and
 * just need a convenient way to wrap them in an AgentLoader.
 *
 * <p>This class is not a Spring component by itself - instances are created programmatically and
 * then registered as beans via factory methods.
 */
@Component
public class AgentStaticLoader implements AgentLoader {

    private final ApplicationContext context;   // 注入 Spring 容器

    public AgentStaticLoader(ApplicationContext context) {
        this.context = context;
    }

    @Override
    @Nonnull
    public List<String> listAgents() {
        // 如果以后还有别的 agent，只要 @Bean("xxx") 即可自动出现
        return Arrays.stream(context.getBeanNamesForType(BaseAgent.class))
                .filter(name -> !name.startsWith("scopedTarget.")) // 去掉 Spring 内部代理名
                .toList();
    }

    @Override
    public BaseAgent loadAgent(String name) {
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("Agent name cannot be null or empty");
        }
        try {
            return context.getBean(name, BaseAgent.class);
        } catch (NoSuchBeanDefinitionException e) {
            throw new NoSuchElementException("Agent not found: " + name);
        }
    }
}