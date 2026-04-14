package com.ye.yeaiagent.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

/**
 * 创建自定义的查询增强器工厂🥱
 */
public class LoveAppContextualQueryAugmenterFactory {


    public static ContextualQueryAugmenter createInstance()
    {
        PromptTemplate emptyContextPromptTemplate = new PromptTemplate(
                """
                        你应该输出以下内容:
                        抱歉,我只能回答恋爱场景的问题,未查询到内容.
                        请您联系编程导航客服来完成人工回答 https://codefather.cn      
                        """
        );
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();

    }
}
