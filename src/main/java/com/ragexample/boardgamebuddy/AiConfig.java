package com.ragexample.boardgamebuddy;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    @Bean
    ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        var advisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
                .queryExpander(MultiQueryExpander.builder().chatClientBuilder(chatClientBuilder.build().mutate()).numberOfQueries(3).includeOriginal(false).build())
               // .queryTransformers(TranslationQueryTransformer.builder().chatClientBuilder(chatClientBuilder.build().mutate()).targetLanguage("English").build())
                .build();
        return chatClientBuilder
                .defaultAdvisors(advisor)
                .build();
    }
}
