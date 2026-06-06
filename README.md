# Spring Boot RAG Assistant 🚀

A lightweight, high-performance Retrieval-Augmented Generation (RAG) system built with **Spring Boot 3.x/4.x**, **LangChain4j**, and **Ollama**. This project serves as a structured repository showcasing the evolution of RAG architectures, starting from a foundational in-memory implementation to advanced retrieval strategies.

---

## 📌 Repository Versioning Strategy

This repository follows a strict **Git Tags & Releases** strategy. Each developmental milestone is tagged in Git, allowing developers to explore specific iterations of the codebase. 

### Version Documentation Path
Instead of cluttering a single `README.md` with details from multiple iterations, each release tag points to its own granular, code-rich developer documentation located in the **[`docs/`](file:///home/vishnum/Desktop/RAG/implementation/docs/)** folder. 

| Release Tag | Focus | Technical Scope | Detailed Documentation |
|:---|:---|:---|:---|
| `v1.0.0-basic-rag` | **Basic RAG Ingestion & Retrieval** | InMemory Store, Ollama LLM & Embeddings, Cosine Similarity | [docs/v1-basic-rag.md](file:///home/vishnum/Desktop/RAG/implementation/docs/v1-basic-rag.md) |
| *Future Releases* | **Advanced RAG (Planned)** | Persistent DB (PgVector/Qdrant), Chunking, Document Parsers, Reranking | TBD |

---

## 🛠️ System Architecture (High-Level)

The application utilizes a classic RAG pattern split into two primary pipelines:

```text
1. INGESTION PIPELINE (On Startup)
   [Local Documents] ──> [Read File Contents] ──> [Generate Embeddings (Ollama)] ──> [InMemory Store]

2. RETRIEVAL & RESPONSE PIPELINE (On Demand /search)
   [User Question] ──> [Generate Query Vector] ──> [Cosine Similarity Search] ──> [Inject Context] ──> [Ollama LLM] ──> [Answer]
```

---

## ⚙️ Prerequisites & Setup

To run this project locally, you need the following installed:

1. **Java 21** or higher
2. **Maven 3.9+**
3. **Ollama** running locally (Download from [ollama.com](https://ollama.com))

### 1. Download Required LLMs
Ensure your local Ollama instance has the necessary models installed:
```bash
# Pull the Chat LLM (Phi-3 Mini)
ollama pull phi3:mini

# Pull the Text Embedding Model (Nomic Embed Text)
ollama pull nomic-embed-text
```

### 2. Run the Application
Clone the repository, navigate to the `implementation` directory, and launch the Spring Boot app:
```bash
# Compile and package the app
./mvnw clean package

# Run the Spring Boot application
./mvnw spring-boot:run
```
By default, the server starts on `http://localhost:8080`.

---

## 📂 Project Structure

```text
implementation/
├── pom.xml                               # Maven build file (Spring Boot & LangChain4j dependencies)
├── docs/                                 # Version-specific markdown documentation
│   └── v1-basic-rag.md                   # Detailed docs for the basic RAG implementation
└── src/
    ├── main/
    │   ├── java/com/rag/implementation/
    │   │   ├── config/                   # Ollama and LangChain4j Bean configurations
    │   │   ├── controller/               # REST Endpoints (/chat, /embed, /compare, /search)
    │   │   ├── service/                  # Ingestion logic & AI Service Interface
    │   │   └── ImplementationApplication.java
    │   └── resources/
    │       ├── application.properties    # Spring configuration properties
    │       └── documents/                # Source knowledge base text documents (.txt)
```

---

## 🤝 Contributing & Portfolio Showcase

This project is part of a developer portfolio showcasing practical implementation of LLM integrations in enterprise Java environments. If you are exploring the codebase:
*   Use `git checkout tags/v1.0.0-basic-rag` to view the initial working system.
*   Check the corresponding documentation in the `docs` folder for detailed code walkthroughs and endpoint breakdowns.
