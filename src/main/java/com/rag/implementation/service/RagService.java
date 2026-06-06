package com.rag.implementation.service;

import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

@Service
public class RagService {

    private final OllamaChatModel ollamaChatModel;

    public RagService(OllamaChatModel ollamaChatModel) {
        this.ollamaChatModel = ollamaChatModel;
    }

    public String callModel(String input){
        String systemPrompt = """
                You are senior software engineer explain concepts
                clean and clearly .
                User question:
                %s
                """.formatted(input);
        return ollamaChatModel.generate(input);
    }
}
