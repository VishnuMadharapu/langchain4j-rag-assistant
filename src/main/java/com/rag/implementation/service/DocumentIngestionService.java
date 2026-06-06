package com.rag.implementation.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class DocumentIngestionService {
    private final OllamaEmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @PostConstruct
    public void ingestDocuments() throws IOException {
        Path paths = Paths.get("src/main/resources/documents");

        Files.list(paths)
                .filter(Files::isRegularFile)
                .forEach(
                        path -> {
                            try {
                                String content = Files.readString(path);
                                TextSegment segment = TextSegment.from(content);
                                Embedding embedding = embeddingModel.embed(content).content();
                                embeddingStore.add(embedding, segment);
                                System.out.println("Stored:"+path.getFileName());
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                );

        System.out.println("Documents stored successfully.");
    }
}
