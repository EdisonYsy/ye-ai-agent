package com.ye.yeaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

public class HttpAiInvoke {
    // 从环境变量获取 API Key，更安全
    private static final String API_KEY = System.getenv("DASHSCOPE_API_KEY");
    private static final String API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

    public static void main(String[] args) {
        // 1. 使用 Hutool 的 JSONObject 构建请求体
        JSONObject requestBody = JSONUtil.createObj()
                .set("model", "qwen-plus")
                .set("input", JSONUtil.createObj()
                        .set("messages", JSONUtil.createArray()
                                .set(JSONUtil.createObj()
                                        .set("role", "system")
                                        .set("content", "You are a helpful assistant."))
                                .set(JSONUtil.createObj()
                                        .set("role", "user")
                                        .set("content", "你是谁？"))
                        )
                )
                .set("parameters", JSONUtil.createObj()
                        .set("result_format", "message"));

        // 2. 使用 Hutool 发送 POST 请求
        try (HttpResponse response = HttpRequest.post(API_URL)
                .bearerAuth(TestApiKey.API_key)  // 关键方法：自动添加 Authorization: Bearer <token>
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .timeout(20000)  // 设置超时时间，单位毫秒
                .execute()) {

            // 3. 处理响应
            if (response.isOk()) {
                String responseBody = response.body();
                System.out.println("响应内容: " + responseBody);

                // 解析返回的 JSON，提取 AI 的回答
                JSONObject jsonResponse = JSONUtil.parseObj(responseBody);
                String answer = jsonResponse.getByPath("output.choices[0].message.content", String.class);
                System.out.println("AI回答: " + answer);
            } else {
                System.err.println("请求失败，状态码: " + response.getStatus());
            }
        }
    }
}