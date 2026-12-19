package com.learning.agent.custom.react;


import com.learning.agent.custom.react.tools.ToolsManager;
import lombok.SneakyThrows;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ReactAgent {

    private static final String systemPromptPath = "classpath:prompts/ReAct_Agent.md";

    private int maxRounds = 30;

    private ToolsManager toolsManager;

    private ChatClient chatClient;


    public ReactAgent(ChatClient chatClient, ToolsManager toolsManager,int maxRounds) {
        this.init(chatClient, toolsManager,maxRounds);
    }


    public ReactAgent(ChatClient chatClient, ToolsManager toolsManager) {
        this.init(chatClient, toolsManager,maxRounds);
    }

    public String run(String userMessage) {
        List<Message> messageList = new ArrayList<>();
        messageList.add(UserMessage.builder().text(userMessage).build());
        int currentRound = 0;
        while (currentRound < maxRounds) {
            currentRound++;

            if (isEndRound(currentRound)) {
                messageList.add(new UserMessage("已达到最大工具调用轮次，请直接给出最终回答，不要再调用工具。"));
            }

            ChatResponse chatResponse = chatClient.prompt().messages(messageList).call().chatResponse();
            if (chatResponse == null || chatResponse.getResult() == null) {
                throw new IllegalStateException("模型响应为空，终止循环");
            }
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            messageList.add(assistantMessage);
            if (!assistantMessage.hasToolCalls()) {
                return assistantMessage.getText();
            }
            ToolResponseMessage message = this.runTool(assistantMessage.getToolCalls());
            messageList.add(message);
        }
        return String.format("循环到达最大轮次%d，Agent 仍然没有给出答案",maxRounds);
    }

    private boolean isEndRound(int currentRound) {
        return currentRound == maxRounds;
    }

    private ToolResponseMessage runTool(List<AssistantMessage.ToolCall> toolCalls) {
        List<ToolResponseMessage.ToolResponse> toolResponses = new ArrayList<>();
        for (AssistantMessage.ToolCall toolCall : toolCalls) {
            String name = toolCall.name();
            String arguments = toolCall.arguments();
            String result = toolsManager.runTool(name, arguments);
            ToolResponseMessage.ToolResponse toolResponse = new ToolResponseMessage.ToolResponse(toolCall.id(), name, result);
            toolResponses.add(toolResponse);
        }
        return ToolResponseMessage.builder().responses(toolResponses).build();


    }


    private void init(ChatClient chatClient, ToolsManager toolsManager,int maxRounds) {
        this.toolsManager = toolsManager;
        this.maxRounds = maxRounds;
        this.chatClient = chatClient.mutate()
                .defaultSystem(systemPrompt())
                .defaultAdvisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
                .defaultTools(toolsManager.getTools()).build();
    }


    @SneakyThrows
    private String systemPrompt() {
        File file = ResourceUtils.getFile(systemPromptPath);
        return Files.readString(file.toPath());
    }


}
