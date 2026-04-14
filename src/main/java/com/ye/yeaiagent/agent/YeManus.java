package com.ye.yeaiagent.agent;

import com.ye.yeaiagent.advisor.MyLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

/**
 * 盛源的超级智能体 拥有自主规划能力 可以直接使用
 */
@Component
public class YeManus extends ToolCallAgent{

    public YeManus(ToolCallback[] availableTools, ChatModel dashscopeChatModel) {
        super(availableTools);
        this.setName("yeManus");

        // 预定义系统提示词
        String SYSTEM_PROMPT = "You are YuManus, an all-capable AI assistant, aimed at solving any task presented by the user.  \n" +
                "\n" +
                "You have various tools at your disposal that you can call upon to efficiently complete complex requests.";
        this.setSystemPrompt(SYSTEM_PROMPT);

        // 下一步骤执行prompt
        String NEXT_STEP_PROMPT = "Based on user needs, proactively select the most appropriate tool or combination of tools.  \n" +
                "\n" +
                "For complex tasks, you can break down the problem and use different tools step by step to solve it.  \n" +
                "\n" +
                "After using each tool, clearly explain the execution results and suggest the next steps.  \n" +
                "\n" +
                "If you want to stop the interaction at any point, use the `terminate` tool/function call.  ";
        this.setNextStepPrompt(NEXT_STEP_PROMPT);

        this.setMaxStep(5);

        // 初始化AI对话客户端
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }
}
