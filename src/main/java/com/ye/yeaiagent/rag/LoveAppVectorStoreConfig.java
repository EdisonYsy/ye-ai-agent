package com.ye.yeaiagent.rag;



import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 恋爱大师AI应用向量数据库配置(初始化基于内存的向量数据库bean)
 */
@Configuration
public class LoveAppVectorStoreConfig {
    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Bean
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        // 加载文档
        List<Document> documentList = loveAppDocumentLoader.loadMarkdowns();
        // 应用文本切词器对文章内容进行切分
//        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documentList);
//        simpleVectorStore.add(splitDocuments);

        // 自动丰富元数据信息组件
        List<Document> documents = myKeywordEnricher.enrichDocuments(documentList);
        simpleVectorStore.add(documents);
        return simpleVectorStore;

    }
}

