package com.rushikesh.knowledge.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.rushikesh.knowledge.config.RagProperties;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

class RagChatServiceTest {

    @Test
    void returnsNoSourcesWhenNothingRelevantIsFound() {
        ChatClient chatClient = mock(ChatClient.class);
        VectorStore vectorStore = mock(VectorStore.class);
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of());

        RagChatService service = new RagChatService(
                chatClient, vectorStore, new RagProperties(5, 0.65));

        RagChatService.Answer answer = service.ask("What is the leave policy?");

        assertThat(answer.sources()).isEmpty();
        assertThat(answer.answer()).contains("could not find");
        // The model must not be called without grounded context.
        verifyNoInteractions(chatClient);
    }
}
