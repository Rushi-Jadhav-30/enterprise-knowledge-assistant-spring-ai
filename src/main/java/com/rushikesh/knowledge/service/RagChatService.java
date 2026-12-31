package com.rushikesh.knowledge.service;

import com.rushikesh.knowledge.config.RagProperties;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/**
 * Query pipeline: embed question -> similarity search in pgvector ->
 * grounded prompt -> chat model -> answer with cited sources.
 */
@Service
public class RagChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final RagProperties properties;

    public RagChatService(ChatClient chatClient, VectorStore vectorStore, RagProperties properties) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.properties = properties;
    }

    public Answer ask(String question) {
        List<Document> matches = vectorStore.similaritySearch(SearchRequest.builder()
                .query(question)
                .topK(properties.topK())
                .similarityThreshold(properties.similarityThreshold())
                .build());

        if (matches.isEmpty()) {
            return new Answer("I could not find relevant information in the knowledge base.", List.of());
        }

        String context = matches.stream()
                .map(doc -> "[" + doc.getMetadata().getOrDefault("source", "unknown") + "]\n" + doc.getText())
                .collect(Collectors.joining("\n\n---\n\n"));

        String answer = chatClient.prompt()
                .user(user -> user.text("""
                        Context:
                        {context}

                        Question: {question}
                        """)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();

        List<String> sources = matches.stream()
                .map(doc -> String.valueOf(doc.getMetadata().getOrDefault("source", "unknown")))
                .distinct()
                .toList();

        return new Answer(answer, sources);
    }

    public record Answer(String answer, List<String> sources) {
    }
}
