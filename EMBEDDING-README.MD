# 🚀 RAG Application using Ollama + Qdrant (Java)

## 📌 Overview

This project demonstrates a **Retrieval-Augmented Generation (RAG)** pipeline using:

* **LLM**: Ollama (`gpt-oss:20b`)
* **Embedding Model**: Ollama (`mxbai-embed-large`)
* **Vector Database**: Qdrant
* **Backend**: Java (LangChain4j compatible)

The system retrieves relevant context from a vector database and uses an LLM to generate accurate responses.

---

## 🧠 Architecture

```
User Query
   ↓
Embedding Model (mxbai-embed-large)
   ↓
Qdrant Vector Search
   ↓
Top-K Relevant Chunks
   ↓
LLM (gpt-oss:20b)
   ↓
Final Answer
```

---

## 🤖 Models Used

### 1. LLM (Text Generation)

* **Model**: `gpt-oss:20b`
* **Provider**: Ollama
* **Purpose**: Generate final answers based on retrieved context

#### ✅ Key Features:

* Large 20B parameter model
* Strong reasoning capabilities
* Fully local (no API cost)

#### ⚠️ Note:

This model **does NOT generate embeddings**. It is only used for text generation.

---

### 2. Embedding Model

| Embedding Model                 | Vector Size | Quality | Speed     |
| ------------------------------- | ----------- | ------- | --------- |
| `nomic-embed-text`              | **768**     | ⭐⭐⭐⭐    | Fast      |
| `all-minilm`                    | **384**     | ⭐⭐⭐     | Very fast |
| `mxbai-embed-large`             | **1024**    | ⭐⭐⭐⭐⭐   | Medium    |
| OpenAI `text-embedding-3-small` | **1536**    | ⭐⭐⭐⭐⭐   | API-based |


* **Model**: `mxbai-embed-large`
* **Provider**: Ollama
* **Vector Size**: **1024**
* **Purpose**: Convert text into vector representations for similarity search


#### ✅ Why this model?

* High-quality embeddings (better semantic understanding)
* Works locally with Ollama
* Ideal for RAG pipelines

---

## 📦 Setup Instructions

### 1. Install Ollama

👉 https://ollama.com

---

### 2. Pull Required Models

```bash
ollama pull gpt-oss:20b
ollama pull mxbai-embed-large
```

---

### 3. Run Ollama

```bash
ollama serve
```

---

### 4. Start Qdrant

Using Docker:

```bash
docker run -p 6333:6333 -p 6334:6334 qdrant/qdrant
```

---

## ⚙️ Qdrant Configuration

When creating a collection:

* **Vector Size**: `1024`
* **Distance Metric**: `Cosine`

Example:

```java
VectorParams.newBuilder()
    .setSize(1024)
    .setDistance(Distance.Cosine)
    .build();
```

---

## 🔌 Embedding API (Ollama)

### Endpoint:

```
POST http://localhost:11434/api/embeddings
```

### Request:

```json
{
  "model": "mxbai-embed-large",
  "prompt": "Your input text here"
}
```

### Response:

```json
{
  "embedding": [0.123, -0.456, ...]  // length = 1024
}
```

---

## 🔍 How It Works

1. Documents are split into smaller chunks
2. Each chunk is converted into a **1024-dimensional vector**
3. Vectors are stored in Qdrant
4. User query is embedded using the same model
5. Qdrant returns top-K similar chunks
6. LLM generates answer using retrieved context

---

## ⚠️ Important Notes

* ✅ Always use the **same embedding model** for indexing and querying
* ❌ Do NOT use `gpt-oss:20b` for embeddings
* ✅ Ensure vector size matches (1024)
* ✅ Use `Float` values for Qdrant vectors

---

## 🚀 Future Improvements

* Add document chunking strategy
* Integrate LangChain4j for cleaner pipeline
* Add re-ranking for better search accuracy
* Add metadata filtering in Qdrant

---

## 🧑‍💻 Tech Stack

* Java 17+
* Ollama (Local LLM + Embeddings)
* Qdrant (Vector DB)
* OkHttp / WebClient (for API calls)

---

## 📌 Summary

| Component   | Tool/Model        |
| ----------- | ----------------- |
| LLM         | gpt-oss:20b       |
| Embedding   | mxbai-embed-large |
| Vector Size | 1024              |
| Vector DB   | Qdrant            |

---

## 🙌 Credits

* Ollama
* Qdrant
* Open-source embedding models

---
