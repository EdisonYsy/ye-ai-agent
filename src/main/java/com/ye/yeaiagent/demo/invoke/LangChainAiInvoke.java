package com.ye.yeaiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;

public class LangChainAiInvoke {

    public static void main(String[] args) {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
                .apiKey(TestApiKey.API_key)
                .modelName("qwen-max")
                .build();
        String answer = qwenChatModel.chat("我是程序员鱼皮,你好啊!");
        System.out.println(answer);
    }
}
