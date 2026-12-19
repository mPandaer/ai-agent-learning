package com.learning.agent.custom.react.tools;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;

@Configuration
public class ToolsManagerConfig {


    @Bean
    public ToolsManager toolsManager(List<AgentTool> agentTools) {
        return new ToolsManager(Arrays.asList(ToolCallbacks.from(agentTools.toArray())));
    }
}
