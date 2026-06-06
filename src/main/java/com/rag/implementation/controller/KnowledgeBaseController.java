package com.rag.implementation.controller;

import com.rag.implementation.service.Assistant;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final Assistant assistant;
    private final OllamaEmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @GetMapping("/search")
    public String search(@RequestParam String query){
        Embedding embedding = embeddingModel.embed(query).content();

        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(embedding)
                .maxResults(1)
                .build();

        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(searchRequest);

        EmbeddingMatch<TextSegment> match = result.matches().get(0);
        //return "Score: " + match.score() + match.embedded().text();

        String context = match.embedded().text();

        String prompt= """
                Answer the question using only context.
                Context:
                %s
                Question:
                %s
                """.formatted(context,query);

        return assistant.chat(context);

    }
}
