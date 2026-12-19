package com.learning.agent.custom.controller;

import com.learning.agent.custom.react.ReactAgent;
import com.learning.agent.custom.react.tools.ToolsManager;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgentController {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ToolsManager toolsManager;


    @GetMapping("/react/run")
    public String agentRun(String message) {
        ReactAgent reactAgent = new ReactAgent(chatClient, toolsManager);
        return reactAgent.run(message);
    }
}
