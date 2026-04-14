package com.ye.yeaiagent.rag;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 基于阿里云百炼知识库的RAG 增强顾问
 */
@Configuration
@Slf4j
public class LoveAppRagCloudAdvisorConfig {
    @Value("${spring.ai.dashscope.api-key}")
    private String dashScopeApiKey = "sk-77c88fc77a3a4a66af37d853d7d2a5c7";


    @Bean
    public Advisor loveAppRagCloudAdvisor(){
        // 1.定义dashscopeapi对象
        DashScopeApi dashScopeApi = new DashScopeApi(dashScopeApiKey);
        // 2.创建文档检索起
        final String KNOWLEDGE_INDEX = "恋爱大师";
        DocumentRetriever documentRetriever = new DashScopeDocumentRetriever(dashScopeApi, DashScopeDocumentRetrieverOptions.builder()
                .withIndexName(KNOWLEDGE_INDEX)
                .build());
        // 3.构建rag advisor
        return RetrievalAugmentationAdvisor.builder()
                 .documentRetriever(documentRetriever)
                 .build();
    }
}
