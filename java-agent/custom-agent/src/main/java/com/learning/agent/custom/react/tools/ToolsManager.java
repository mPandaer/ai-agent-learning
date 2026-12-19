package com.learning.agent.custom.react.tools;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ToolsManager {
    private Map<String,ToolCallback> toolCallbackMap;


    public ToolsManager(List<ToolCallback> toolCallbacks) {
        this.init(toolCallbacks);
    }

    /**
     * 初始化 ToolsManager
     * @param toolCallbacks
     */
    private void init(List<ToolCallback> toolCallbacks) {
        if (CollectionUtils.isEmpty(toolCallbacks)) {
            this.toolCallbackMap = new HashMap<>();
            return;
        }
        this.toolCallbackMap = toolCallbacks.stream()
                .collect(Collectors.toMap(item -> item.getToolDefinition().name(),
                        Function.identity()));
    }

    public List<ToolCallback> getTools() {
        return toolCallbackMap.values().stream().toList();
    }


    public String runTool(String toolName,String toolParams) {
        ToolCallback toolCallback = toolCallbackMap.get(toolName);
        if (ObjectUtils.isEmpty(toolCallback)) {
            return String.format("工具%s 不存在",toolName);
        }
        try {
            return toolCallback.call(toolParams);
        }catch (Exception e) {
            return String.format("工具调用失败，失败原因：%s %s",e.getClass().getSimpleName(),e.getMessage());
        }
    }


}
