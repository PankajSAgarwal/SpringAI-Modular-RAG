# Modular RAG

## Dependency
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-rag</artifactId>
</dependency>

## RetreivalAugmentationAdvisor and VectorStoreDocumentRetriever
- `RetreivalAugmentationAdvisor` can help in below scenarios where `QuestionAnswerAdvisor` will not be of help
  - Ensuring that question being asked is in the same language as the documents being queried from VectorStore
  - To increase the accuracy of documents found when querying the vectorstore by focussing the user's query 
- `RetreivalAugmentationAdvisor` is a modular RAG advisor that lets to customize its behaviour by plugging in components that alter the advisor's behavior


### code
```java
 @Bean
ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
    var advisor = RetrievalAugmentationAdvisor.builder()
            .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
            .build();
    return chatClientBuilder
            .defaultAdvisors(advisor)
            .build();
    }
```
## Rewriting the user's query using RewriteQueryTransformer
- `RewriteQueryTransformer` rewrites user's query to be more concise and clear cut by using an LLM via `ChatClient`
### code
```java
@Bean
ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
    var advisor = RetrievalAugmentationAdvisor.builder()
            .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
            .queryTransformers(RewriteQueryTransformer.builder().chatClientBuilder(chatClientBuilder.build().mutate()).build())
            .build();
    return chatClientBuilder
            .defaultAdvisors(advisor)
            .build();
    }
```
## Translating user query
