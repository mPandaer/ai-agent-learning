package com.learning.agent.custom.react.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTool implements AgentTool {


    @Tool(name = "get_weather",description = "根据城市名称获取天气信息")
    public String getWeather(@ToolParam(description = "城市名称，比如：成都 北京") String name) {
        if ("成都".equals(name)) {
            return "今天大太阳";
        }
        return "今天下大雪";
    }
}
