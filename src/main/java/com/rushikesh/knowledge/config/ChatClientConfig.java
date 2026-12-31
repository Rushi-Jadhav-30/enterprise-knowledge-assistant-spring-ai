package com.rushikesh.knowledge.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are an enterprise knowledge assistant.
                        Answer only from the supplied context.
                        If the context does not contain the answer, say so clearly.
                        Cite sources using the bracketed source names provided.
                        """)
                .build();
    }
}
