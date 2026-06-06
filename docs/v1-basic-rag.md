# Developer Documentation: Release `v1.0.0-basic-rag` 📚

This document details the architectural patterns, dependencies, endpoints, configurations, and implementation details for the **Basic RAG** flow release.

---

## 📦 Dependencies & Versions

The project is built on **Java 21** and **Spring Boot 4.0.6**. The RAG orchestration is handled by **LangChain4j 0.35.0** using **Ollama** as the local provider for both LLM chat and text embeddings.

Here is the breakdown of the dependencies used in `pom.xml`:

| Dependency Group & Artifact | Version | Role in the Project |
|:---|:---|:---|
| `org.springframework.boot:spring-boot-starter-webmvc` | *Inherited (4.0.6)* | Provides the REST API capabilities and Tomcat container. |
| `org.projectlombok:lombok` | *Optional* | Minimizes boilerplate code (e.g., `@RequiredArgsConstructor`). |
| `dev.langchain4j:langchain4j` | `0.35.0` | Core LangChain4j framework containing standard abstractions (`TextSegment`, `EmbeddingStore`, `AiServices`). |
| `dev.langchain4j:langchain4j-ollama` | `0.35.0` | Ollama-specific integration module providing chat and embedding model clients. |

### Maven Configuration Snippet (`pom.xml`)
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>dev.langchain4j</groupId>
        <artifactId>langchain4j</artifactId>
        <version>0.35.0</version>
    </dependency>
    <dependency>
        <groupId>dev.langchain4j</groupId>
        <artifactId>langchain4j-ollama</artifactId>
        <version>0.35.0</version>
    </dependency>
</dependencies>
```

---

## ⚙️ Initializations & Spring Beans

The system instantiates several key infrastructure beans inside two main configuration classes: `OllamaConfig` and `RAGCongig`.

### 1. Ollama Configurations (`OllamaConfig.java`)
This class configures connections to the local Ollama instance (running at `http://localhost:11434`) for both generative chat and text embedding models.

*   **`OllamaChatModel`**: Client bean for generating chat responses. It uses the `phi3:mini` model (a lightweight, highly efficient LLM) and is configured with a 2-minute request timeout to prevent hanging.
*   **`OllamaEmbeddingModel`**: Client bean for generating numerical vectors representing text. It uses the `nomic-embed-text` model (designed specifically for high-quality semantic text embedding).

```java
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
```

### 2. LangChain4j & Core RAG Beans (`RAGCongig.java`)
This configuration sets up the in-memory vector database and registers the dynamic AI Service.

*   **`EmbeddingStore<TextSegment>`**: Acts as our vector database. For this basic version, we instantiate an **`InMemoryEmbeddingStore`**, which stores vectors and corresponding text chunks in-memory. This is fast and ideal for local prototyping.
*   **`Assistant`**: A LangChain4j AI Service. LangChain4j allows developers to define interface declarations for LLM tasks, and uses reflection on startup to generate concrete implementations that automatically wrap LLM interactions.

```java
package com.rag.implementation.config;

import com.rag.implementation.service.Assistant;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RAGCongig {

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public Assistant assistant(ChatLanguageModel chatLanguageModel){
        return AiServices.create(Assistant.class, chatLanguageModel);
    }
}
```

### 3. The `Assistant` AI Service Definition (`Assistant.java`)
The `Assistant` interface uses the `@SystemMessage` annotation to inject instructions to the LLM. It forces the LLM to behave like a Spring Boot assistant and respond using context strictly when possible.

```java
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
```

---

## 📥 Ingestion Pipeline

The document ingestion happens automatically on application startup using Spring's `@PostConstruct` lifecycle hook.

### Ingestion Data Flow
```text
[Startup]
   │
   ▼
Read all files in "src/main/resources/documents"
   │
   ├──> For each document (.txt file):
   │       1. Read content as String.
   │       2. Wrap content in a TextSegment.
   │       3. Embed content using OllamaEmbeddingModel -> returns 768-dimensional float vector.
   │       4. Add (Embedding Vector + TextSegment) to InMemoryEmbeddingStore.
   ▼
[Ingestion Complete]
```

### Code Implementation (`DocumentIngestionService.java`)
```java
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
```

---

## ⚡ REST Endpoints & Functionality

The application exposes four endpoints. Each serves a specific purpose in explaining LLMs, vector embeddings, semantic search, and basic RAG.

### 1. Direct LLM Query Endpoint
*   **Path:** `/chat`
*   **HTTP Method:** `GET`
*   **Query Parameter:** `input` (String)
*   **Description:** Directly queries the local Ollama LLM (`phi3:mini`) without any context retrieval. Useful for testing raw LLM responses.

#### Code Snippet (`RagController.java` & `RagService.java`)
```java
// Controller
@GetMapping("/chat")
public String getResponse(@RequestParam String input){
    return service.callModel(input);
}

// Service implementation
public String callModel(String input){
    String systemPrompt = """
            You are senior software engineer explain concepts
            clean and clearly .
            User question:
            %s
            """.formatted(input);
    return ollamaChatModel.generate(input);
}
```

---

### 2. Generate Vector Embeddings Endpoint
*   **Path:** `/embed`
*   **HTTP Method:** `GET`
*   **Query Parameter:** `text` (String)
*   **Description:** Passes a string input to the `OllamaEmbeddingModel` to generate its 768-dimensional numerical representation (vector) and returns the first 10 dimensions for validation.

#### Code Snippet (`EmbeddingController.java`)
```java
@GetMapping("/embed")
public String getEmbeddings(@RequestParam String text){
    System.out.println("Input text:"+text);
    Embedding embedding = embeddingModel.embed(text).content();
    float[] vector = embedding.vector();
    return Arrays.toString(Arrays.copyOf(vector, 10));
}
```

---

### 3. Semantic Similarity Comparison Endpoint
*   **Path:** `/compare`
*   **HTTP Method:** `GET`
*   **Query Parameters:** `text1` (String), `text2` (String)
*   **Description:** Generates embeddings for two texts and computes their **Cosine Similarity**. Cosine similarity measures the angle between two vectors in a high-dimensional space, yielding a score between `-1.0` (opposite) and `1.0` (identical semantic meaning).

#### Code Snippet (`EmbeddingController.java`)
```java
@GetMapping("/compare")
public String compareEmbeddings(@RequestParam String text1, @RequestParam String text2){
    Embedding embedding1 = embeddingModel.embed(text1).content();
    Embedding embedding2 = embeddingModel.embed(text2).content();

    float[] vector1 = embedding1.vector();
    float[] vector2 = embedding2.vector();

    double similarity = cosineSimilarity(vector1, vector2);
    return "Similarity score:" + similarity;
}

private double cosineSimilarity(float[] vector1, float[] vector2){
    double dotProduct = 0.0;
    double norm1 = 0.0;
    double norm2 = 0.0;

    for(int i = 0; i < vector1.length; i++){
        dotProduct += vector1[i] * vector2[i];
        norm1 += Math.pow(vector1[i], 2);
        norm2 += Math.pow(vector2[i], 2);
    }
    return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
}
```

---

### 4. Knowledge Base RAG Search Endpoint
*   **Path:** `/search`
*   **HTTP Method:** `GET`
*   **Query Parameter:** `query` (String)
*   **Description:** Performs semantic search on the `InMemoryEmbeddingStore` to retrieve the most similar context, prepares a prompt containing context + question, and feeds it to the `Assistant` LLM.
*   *Implementation Note:* The controller generates a prompt string combining context and query, but returns `assistant.chat(context)`.

#### Code Snippet (`KnowledgeBaseController.java`)
```java
@GetMapping("/search")
public String search(@RequestParam String query){
    // 1. Embed query
    Embedding embedding = embeddingModel.embed(query).content();

    // 2. Build search request to find top 1 match
    EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
            .queryEmbedding(embedding)
            .maxResults(1)
            .build();

    // 3. Search database
    EmbeddingSearchResult<TextSegment> result = embeddingStore.search(searchRequest);
    EmbeddingMatch<TextSegment> match = result.matches().get(0);
    String context = match.embedded().text();

    // 4. Construct prompt (ready for structured retrieval prompts)
    String prompt = """
            Answer the question using only context.
            Context:
            %s
            Question:
            %s
            """.formatted(context, query);

    // 5. Query the Assistant AI Service passing context
    return assistant.chat(context);
}
```

---

## 💻 Local Testing Walkthrough

To verify your basic RAG endpoints, you can execute the following API calls (e.g., using `curl` or browser address bar):

1.  **Direct Chat:**
    ```bash
    curl "http://localhost:8080/chat?input=What+is+Java"
    ```
2.  **Generate Embeddings:**
    ```bash
    curl "http://localhost:8080/embed?text=Spring+Boot"
    # Output: [-0.01235, 0.04561, -0.00931, ...] (returns 10 dimensions)
    ```
3.  **Compare Semantic Similarity:**
    ```bash
    curl "http://localhost:8080/compare?text1=soccer&text2=football"
    # Output: Similarity score: 0.824...
    ```
4.  **RAG Knowledge Base Search:**
    ```bash
    curl "http://localhost:8080/search?query=What+is+dependency+injection"
    # Returns the response retrieved from spring.txt or java.txt context.
    ```
