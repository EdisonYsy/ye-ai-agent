package com.ye.yeaiagent.app;

import com.ye.yeaiagent.advisor.MyLoggerAdvisor;
import com.ye.yeaiagent.chatmemory.FileBasedChatMemory;
import com.ye.yeaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。"
            + "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；"
            + "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。"
            + "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    /**
     * 初始化恋爱AI应用 APP客户端
     * @param dashscopeChatModel 指定从bean容器中提取阿里大模型
     */
    public LoveApp(ChatModel dashscopeChatModel){
        // 初始化基于文件的对话记忆对象
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        FileBasedChatMemory fileBasedChatMemory = new FileBasedChatMemory(fileDir);
        ChatMemory chatMemory = new InMemoryChatMemory();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(
//                                chatMemory
                        fileBasedChatMemory
                        ),
//                        // 自定义的日志拦截器 用于打印info类型的日志 补充
                        new MyLoggerAdvisor()
//                        // 自定义Re2拦截器 用于提升大模型推理能力
//                        new ReReadingAdvisor()
                )
                 .build();
    }

    /**
     * 恋爱AI应用的对话方法 支持多轮对话记忆
     * @param message 对话文本
     * @param chatId 对话ID 用于隔离会话
     * @return 大模型响应
     */
    public String doChat(String message,String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult()
                .getOutput()
                .getText();
        log.info("content: {}",content);
        return content;
    }

    /**
     * 恋爱AI应用的对话方法 支持多轮对话记忆 SSE流式传输
     * @param message 对话文本
     * @param chatId 对话ID 用于隔离会话
     * @return 大模型响应
     */
    public Flux<String> doChatByStream(String message, String chatId){
        return chatClient
                .prompt()
                .user(message)
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .stream()
                .content();
    }


    record LoveReport(String title, List<String> suggestions){}
    /**
     * 恋爱AI应用的对话方法 支持多轮对话记忆  实战结构化输出 输出报告
     * @param message 对话文本
     * @param chatId 对话ID 用于隔离会话
     * @return 大模型响应
     */
    public LoveReport doChatWithReport(String message,String chatId){
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话都要生成恋爱结果,标题为{用户名}的恋爱报告,内容为建议列表")
                .user(message)
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);

        log.info("LoveReport: {}",loveReport);
        return loveReport;
    }

    // AI恋爱知识库问答功能 - 内存向量数据库
    @Resource
    private VectorStore loveAppVectorStore;
    // 阿里云百炼云知识库
    @Resource
    private Advisor loveAppRagCloudAdvisor;
    // PgVector
//    @Resource
//    private VectorStore pgVectorVectorStore;
    // 查询重写器
    @Resource
    private QueryRewriter queryRewriter;

    /**
     * Rag对话 利用内存向量数据库完成
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message,String chatId){
        // 改写用户提示词
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);


        ChatResponse chatResponse = chatClient
                .prompt()
                .user(rewrittenMessage) // 使用改写后的查询
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .advisors(new MyLoggerAdvisor())
                // 应用RAG advisor - 内存向量数据库
                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                // 应用RAG advisor - 云知识库
//                .advisors(loveAppRagCloudAdvisor)
                // 应用RAG - 基于PgVector
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用RAG - 基于自定义的RAG检索增强器 - RetrievalAugmentationAdvisor 文档查询过滤 + 上下文增强
//                .advisors(LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(loveAppVectorStore,"已婚"))
                .call()
                .chatResponse();
        String content = chatResponse.getResult()
                .getOutput()
                .getText();
        log.info("content: {}",content);
        return content;
    }

    // AI恋爱大师调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * AI恋爱报告功能 支持调用工具
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message,String chatId){
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .advisors(new MyLoggerAdvisor())
                .tools(allTools)
                .call()
                .chatResponse();

        String content = response.getResult().getOutput().getText();
        log.info("content: {}",content);
        return content;
    }

    // AI 调用MCP服务
    @Resource
    private ToolCallbackProvider toolCallbackProvider;


    /**
     * AI恋爱报告功能 调用mcp服务
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMcp(String message,String chatId){
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors( // 设置获取的会话ID的历史记录 以及 获取的数据条数
                        advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .advisors(new MyLoggerAdvisor())
                .tools(toolCallbackProvider) // 外接MCP服务提供的工具
                .call()
                .chatResponse();

        String content = response.getResult().getOutput().getText();
        log.info("content: {}",content);
        return content;
    }

}
