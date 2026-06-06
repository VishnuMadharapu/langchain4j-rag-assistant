package com.rag.implementation.config;

import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.model.ollama.OllamaChatModel;

import java.time.Duration;

@Configuration
public class OllamaConfig {

    @Bean
    public OllamaChatModel ollamaChatModel(){
        return OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("phi3:mini")
                .timeout(Duration.ofMinutes(2))
                .build();
    }

    @Bean
    public OllamaEmbeddingModel ollamaEmbeddingModel(){
        return OllamaEmbeddingModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("nomic-embed-text")
                .timeout(Duration.ofMinutes(2))
                .build();
    }

}
