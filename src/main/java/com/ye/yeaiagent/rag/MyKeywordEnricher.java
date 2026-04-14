package com.ye.yeaiagent.rag;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 利用AI大模型的文档元信息增强器(补充关键词)组件
 */
@Component
public class MyKeywordEnricher {
    @Resource
    private DashScopeChatModel dashScopeChatModel;

    public  List<Document> enrichDocuments(List<Document> documents){
        KeywordMetadataEnricher keywordMetadataEnricher = new KeywordMetadataEnricher(dashScopeChatModel,5);
        return keywordMetadataEnricher.apply(documents);
    }
}
