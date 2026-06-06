package com.rag.implementation.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface Assistant {

    @SystemMessage("""
            You are a helpful Spring Boot assistant.
            Answer only using the provided context when possible.
            If the answer is not present in the context, say that the information is not available in the knowledge base.
            """)
    String chat(@UserMessage String userMessage);
}
