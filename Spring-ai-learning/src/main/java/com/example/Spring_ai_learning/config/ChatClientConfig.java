package com.example.Spring_ai_learning.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

//    @Bean
//    public SessionService sessionService() {
//
//        return DefaultSessionService.builder()
//                .sessionRepository(
//                        InMemorySessionRepository.builder().build()
//                )
//                .build();
//    }

    @Bean
    public ChatClient memoryChatClient(
            ChatClient.Builder builder,
            SessionService sessionService) {

        return builder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .build();
    }
}