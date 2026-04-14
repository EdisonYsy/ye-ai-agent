package com.ye.yeaiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.ye.yeaiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 抽象基础代理类 BaseAgent 用于管理代理状态和执行流程
 *
 * 提供状态转换、内存管理和基于步骤的执行循环的基础功能
 *
 * 子类必须实现step方法
 */
@Data
@Slf4j
public abstract class BaseAgent {
    // 名称
    private String name;
    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 代理状态
    private AgentState state = AgentState.IDLE;

    // 执行步骤控制
    private int currentStep = 0;
    private int maxStep = 5;

    // LLM大模型定义
    private ChatClient chatClient;

    // 上下文记忆功能 - 自主维护上下文
    private List<Message> messageList = new ArrayList<>();

    /**
     * 运行方法 循环模式
     * @param userPrompt 用户提示词
     * @return
     */
    public String run(String userPrompt){
        if(this.state != AgentState.IDLE){
            // 未处在空闲模式 无法执行
            throw new RuntimeException("Cannot run agent from state" + this.state);
        }
        if(StrUtil.isBlank(userPrompt)){
            // 用户提示词为空 不执行
            throw new RuntimeException("Cannot run agent with empty user prompt");
        }
        // 执行 更改状态
        this.state = AgentState.RUNNING;

        // 记录消息上下文
        messageList.add(new UserMessage(userPrompt));

        // 定义结果列表
        List<String> results = new ArrayList<>();

        try{
            // AgentLoop
            for(int i = 0 ; i < maxStep && state != AgentState.FINISHED; i++){
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Execute Step {}/{}", stepNumber,maxStep);
                // 单步执行
                String stepResult = step();
                String result = "Step" + currentStep + ":" + stepResult;
                results.add(result);
            }

            if(currentStep >= maxStep){
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps(" + maxStep + ")");
            }

            return String.join("\n",results);
        }catch (Exception e){
            state = AgentState.ERROR;
            log.error("error executing agent",e);
            return "执行错误" + e.getMessage();
        }finally{
            cleanup(); //清理资源
        }
    }

    /**
     *  流式输出方法
     * @param userPrompt
     * @return
     */
    public SseEmitter runStream(String userPrompt){
        SseEmitter sseEmitter = new SseEmitter(180000L);
        // 使用线程异步处理 避免阻塞主线程
        CompletableFuture.runAsync(()->{
            if(this.state != AgentState.IDLE){
                try {
                    sseEmitter.send("错误,无法从状态运行代理" + this.state);
                } catch (IOException e) {
                    sseEmitter.completeWithError(e);
                }
                sseEmitter.complete();
                return;
            }
            if(StrUtil.isBlank(userPrompt)){
                // 用户提示词为空 不执行
                try {
                    sseEmitter.send("错误,不能使用空提示词运行代理" + this.state);
                } catch (IOException e) {
                    sseEmitter.completeWithError(e);
                }
                sseEmitter.complete();
                return;
            }
            // 执行 更改状态
            this.state = AgentState.RUNNING;

            // 记录消息上下文
            messageList.add(new UserMessage(userPrompt));

            // 定义结果列表
            List<String> results = new ArrayList<>();

            try{
                // AgentLoop
                for(int i = 0 ; i < maxStep && state != AgentState.FINISHED; i++){
                    int stepNumber = i + 1;
                    currentStep = stepNumber;
                    log.info("Execute Step {}/{}", stepNumber,maxStep);
                    // 单步执行
                    String stepResult = step();
                    String result = "Step" + currentStep + ":" + stepResult;
                    results.add(result);
                    // 每完成一步 输出当前的结果到sse
                    sseEmitter.send(result);
                }

                if(currentStep >= maxStep){
                    state = AgentState.FINISHED;
                    results.add("Terminated: Reached max steps(" + maxStep + ")");
                    sseEmitter.send("执行结束,达到最大步骤:" + this.getMaxStep());
                }
                // 正常完成
                sseEmitter.complete();
            }catch (Exception e){
                state = AgentState.ERROR;
                log.error("error executing agent",e);
                try {
                    sseEmitter.send("执行错误" + e.getMessage());
                } catch (IOException ex) {
                    sseEmitter.completeWithError(ex);
                }
//                sseEmitter.complete();
            }finally{
                cleanup(); //清理资源
            }
        });
        // 设置超时回调
        sseEmitter.onTimeout(()->{
            this.state = AgentState.ERROR;
            this.cleanup();
            log.warn("SSE connection timeout");
        });

        sseEmitter.onCompletion(()->{
            if(this.state == AgentState.RUNNING){
                this.state = AgentState.FINISHED;
            }

        });
        return sseEmitter;
    }


    // 定义单个步骤
    public abstract String step();

    /**
     * 清理资源
     */
    protected void cleanup(){

    }
}
