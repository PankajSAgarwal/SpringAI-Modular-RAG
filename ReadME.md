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

- If a German user were to ask , the question will first be translated to English by `TranslationQueryTransformer`. Then that will be given to `RewriteQueryTransformer` and be re-written to something more focussed.
- Response will be in German as well
```java
@Bean
ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
    var advisor = RetrievalAugmentationAdvisor.builder()
            .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
            .queryTransformers(TranslationQueryTransformer.builder().chatClientBuilder(chatClientBuilder.build().mutate()).targetLanguage("English").build())
            .build();
    return chatClientBuilder
            .defaultAdvisors(advisor)
            .build();
    }
```

- User Query in german
```noformat
http :8080/ask question="Was ist das Burger Force Field und wie kann ich es im Spiel Burger Battle spielen?" \
gameTitle="Burger Battle" -b
```
- Response
```noformat
{
    "answer": "Das Burger Force Field schützt deinen Burger jetzt vor allen Battle Cards. Es kann während deines Zuges gespielt werden.",
    "gameTitle": "Burger Battle"
}
```

## Expanding user query
- `MultiQueryExpander` expands an user query by creating multiple queries, each a different way of saying the original
- if `numberOfQueries` is 5 then MultiQueryExpander produces 6 queries , 5 new queires and one original
- To exclude original query use includeOriginal(false)
```java
@Bean
ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
    var advisor = RetrievalAugmentationAdvisor.builder()
            .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
            .queryExpander(MultiQueryExpander.builder().chatClientBuilder(chatClientBuilder.build().mutate()).numberOfQueries(5).includeOriginal(false).build())
           // .queryTransformers(TranslationQueryTransformer.builder().chatClientBuilder(chatClientBuilder.build().mutate()).targetLanguage("English").build())
            .build();
    return chatClientBuilder
            .defaultAdvisors(advisor)
            .build();
}
```
