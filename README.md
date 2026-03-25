# Vector Database — Complete Learning Guide

A comprehensive study guide covering Vector Database concepts, internals, similarity search, and full Java integration with Qdrant — including the RAG (Retrieval-Augmented Generation) pattern.

---

## Table of Contents

- [What is a Vector Database?](#what-is-a-vector-database)
- [How Embeddings Work](#how-embeddings-work)
- [The Full Pipeline](#the-full-pipeline)
- [Similarity Search & Distance Metrics](#similarity-search--distance-metrics)
- [Index Algorithms](#index-algorithms)
- [Popular Vector Databases Compared](#popular-vector-databases-compared)
- [Using Qdrant with Java](#using-qdrant-with-java)
    - [Setup & Dependencies](#setup--dependencies)
    - [Connect to Qdrant](#connect-to-qdrant)
    - [Create a Collection](#create-a-collection)
    - [Insert Vectors](#insert-vectors)
    - [Search Vectors](#search-vectors)
    - [Filtered Search](#filtered-search)
    - [Delete & Update](#delete--update)
- [RAG Pattern (Retrieval-Augmented Generation)](#rag-pattern-retrieval-augmented-generation)
- [LangChain4j Integration](#langchain4j-integration)
- [Key Concepts to Remember](#key-concepts-to-remember)
- [Quick Reference](#quick-reference)

---

## What is a Vector Database?

A traditional database answers: *"give me the row where `id = 42`"*

A vector database answers: *"give me the things most **similar** to this"*

Everything — text, images, audio, code — can be converted into a list of numbers called an **embedding vector** by an AI model. Similar things produce vectors that are mathematically close together in space. A vector DB stores those vectors and lets you search by proximity at massive scale.

```
Traditional DB query:    SELECT * FROM articles WHERE id = 42
Vector DB query:         Find the 5 articles most similar to "how does Kafka replication work?"
```

### Real-world use cases

| Use Case | Description |
|----------|-------------|
| **Semantic search** | Find documents by meaning, not just keywords |
| **RAG (chatbots)** | Retrieve context to feed into an LLM |
| **Recommendation** | "Users who liked this also liked..." |
| **Image search** | Find visually similar images |
| **Duplicate detection** | Find near-duplicate content |
| **Anomaly detection** | Find data points far from all clusters |

---

## How Embeddings Work

An **embedding model** (e.g. OpenAI `text-embedding-3-small`, or `sentence-transformers/all-MiniLM-L6-v2`) converts any piece of data into a fixed-length array of floats:

```
"Apache Kafka is a distributed log"  ──▶  [0.12, -0.84, 0.37, 0.91, ...]  (1536 numbers)
"Kafka uses partitions and offsets"  ──▶  [0.14, -0.79, 0.41, 0.88, ...]  (1536 numbers)
"I love playing football"            ──▶  [-0.63, 0.22, -0.51, 0.03, ...]  (1536 numbers)
```

The first two vectors are **close** to each other (similar meaning). The third is **far away** (different topic). This is the foundation of all vector search.

### Vector space intuition

```
         Fruits cluster             Animals cluster
         ┌──────────────┐           ┌──────────────┐
         │ apple  mango │           │  dog   cat   │
         │ banana grape │           │  lion  eagle │
         └──────────────┘           └──────────────┘


                    Tech words cluster
                    ┌──────────────┐
                    │ API   cache  │
                    │ vector index │
                    └──────────────┘
```

Similar concepts cluster together. A query for "orange" would land near the fruits cluster. A query for "puppy" would land near the animals cluster.

---

## The Full Pipeline

```
┌────────────┐    ┌─────────────────┐    ┌──────────────────────────────┐    ┌──────────────────┐
│  Raw data  │───▶│ Embedding model │───▶│         Vector DB            │───▶│   Query result   │
│            │    │                 │    │                              │    │                  │
│ text, docs │    │ OpenAI          │    │ stores vectors + metadata    │    │ top-K similar    │
│ images     │    │ sentence-bert   │    │ HNSW / IVF index             │    │ vectors +        │
│ audio      │    │ all-MiniLM      │    │ Qdrant, Pinecone, Weaviate   │    │ similarity score │
└────────────┘    └─────────────────┘    └──────────────────────────────┘    └──────────────────┘
  1. raw data         2. encode               3. index + store                  4. search result
```

### Indexing phase (done once)
1. Take your raw documents / images / data
2. Run each through an embedding model → get a vector
3. Store the vector + metadata (payload) in the vector DB
4. The DB builds an ANN index for fast retrieval

### Query phase (every request)
1. Take the user's query text
2. Embed it using the **same model** used during indexing
3. Pass the query vector to the DB → get top-K nearest vectors
4. Return the associated metadata/documents

---

## Similarity Search & Distance Metrics

The DB finds vectors "closest" to the query vector. "Closest" is defined by a **distance metric**:

### Cosine similarity (best for text)
Measures the **angle** between two vectors. Magnitude doesn't matter — only direction.
- Score range: -1 (opposite) to 1 (identical)
- Best for: all text/NLP embeddings

```
cosine_similarity(A, B) = (A · B) / (|A| × |B|)
```

### Dot product (best for normalized vectors)
Fastest to compute. Works when vectors are already normalized to unit length.
- Best for: normalized embeddings, maximum performance

### Euclidean distance (best for spatial data)
Measures straight-line distance between two points.
- Best for: image embeddings, spatial/geographic data

```
distance(A, B) = √( Σ (Aᵢ - Bᵢ)² )
```

### When to use which

| Metric | Use when |
|--------|----------|
| `Cosine` | Text search, semantic similarity, NLP tasks |
| `Dot` | Pre-normalized vectors, maximum speed |
| `Euclid` | Image embeddings, coordinates, sensor data |

---

## Index Algorithms

Doing an exact nearest neighbour search across millions of high-dimensional vectors is too slow. Vector DBs use **Approximate Nearest Neighbour (ANN)** algorithms:

### HNSW — Hierarchical Navigable Small World (default in Qdrant)

Builds a multi-layer graph where each node connects to its nearest neighbours. Search navigates from coarse upper layers to fine lower layers — like zooming into a map.

```
Layer 2 (coarse):   A ────── D
                    │
Layer 1 (medium):   A ── B ── D ── F
                    │    │
Layer 0 (fine):     A─B─C─D─E─F─G─H   ← all vectors are here
                         ↑
                     query starts at layer 2, navigates down
```

- **Pros**: Very fast queries (milliseconds at millions of vectors), high recall
- **Cons**: Higher memory usage, slower to build

### IVF — Inverted File Index

Clusters vectors into buckets (like a hash map). Query only searches the nearest few buckets.

- **Pros**: Lower memory, faster to build
- **Cons**: Slightly lower recall than HNSW

> **For local dev/learning**: Don't worry about choosing — Qdrant uses HNSW by default and it works great out of the box.

---

## Popular Vector Databases Compared

| Database | Best for | Java support | Hosting | Notes |
|----------|----------|--------------|---------|-------|
| **Qdrant** | General purpose, high performance | Official Java client | Self-hosted / Cloud | Best for learning — excellent docs |
| **Pinecone** | Managed, zero-ops | REST / unofficial SDK | Cloud only | Easiest to start, no infra needed |
| **Weaviate** | GraphQL + vector hybrid search | Official Java client | Self-hosted / Cloud | Strong for hybrid keyword+vector |
| **Milvus** | Massive scale (billions of vectors) | Official Java SDK | Self-hosted / Cloud | Most complex, highest throughput |
| **pgvector** | Already using PostgreSQL | JDBC (standard) | Self-hosted | Add vector search to existing Postgres |
| **Chroma** | Local dev / prototyping | HTTP client | Self-hosted | Simplest to run, no production hardening |

> **Recommendation for Java developers**: Start with **Qdrant** — it has the best official Java client, runs with one Docker command, and has clean API design.

---

## Using Qdrant with Java

### Setup & Dependencies

**Step 1 — Start Qdrant with Docker:**

```bash
docker run -p 6333:6333 -p 6334:6334 qdrant/qdrant
```

- Port `6333` → REST API (browser UI at `http://localhost:6333/dashboard`)
- Port `6334` → gRPC API (used by the Java client)

**Step 2 — Add Maven dependency:**

```xml
<dependency>
    <groupId>io.qdrant</groupId>
    <artifactId>client</artifactId>
    <version>1.9.0</version>
</dependency>
```

**Step 3 — For generating embeddings, add (optional — choose one):**

```xml
<!-- OpenAI Java SDK -->
<dependency>
    <groupId>com.openai</groupId>
    <artifactId>openai-java</artifactId>
    <version>0.8.0</version>
</dependency>

<!-- OR: LangChain4j (recommended — integrates embeddings + vector DB together) -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-qdrant</artifactId>
    <version>0.31.0</version>
</dependency>
```

---

### Connect to Qdrant

```java
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;

// Local connection (gRPC — recommended for production, faster than REST)
QdrantClient client = new QdrantClient(
    QdrantGrpcClient.newBuilder("localhost", 6334, false).build()
);

// Cloud connection (Qdrant Cloud) — add your API key
QdrantClient cloudClient = new QdrantClient(
    QdrantGrpcClient.newBuilder("your-cluster.cloud.qdrant.io", 6334, true)
        .withApiKey("your-api-key")
        .build()
);

// Always close the client when done
client.close();
```

---

### Create a Collection

A **collection** is like a table in a relational DB. You define:
- **Vector size**: must match your embedding model's output dimension
- **Distance metric**: Cosine / Dot / Euclid

```java
import io.qdrant.client.grpc.Collections.*;

// Create a collection named "articles"
// Vector size must match your embedding model:
//   1536 → OpenAI text-embedding-3-small
//   3072 → OpenAI text-embedding-3-large
//    384 → ollama sentence-transformers/all-MiniLM-L6-v2 (free, runs locally)
client.createCollectionAsync("articles",
    VectorsConfig.newBuilder()
        .setParams(VectorParams.newBuilder()
            .setSize(1536)
            .setDistance(Distance.Cosine)  // best for text
            .build())
        .build()
).get();

// Check it was created
List<String> collections = client.listCollectionsAsync().get();
System.out.println(collections); // [articles]

// Get collection details (count, disk size, index status)
CollectionInfo info = client.getCollectionInfoAsync("articles").get();
System.out.println("Vector count: " + info.getVectorsCount());
```

**Distance metric quick reference:**

```java
Distance.Cosine   // text embeddings (most common)
Distance.Dot      // normalized vectors (fastest)
Distance.Euclid   // image / spatial embeddings
```

---

### Insert Vectors

Each **point** = one vector + optional metadata (payload). IDs can be integers or UUIDs.

```java
import io.qdrant.client.PointIdFactory;
import io.qdrant.client.ValueFactory;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Points.*;

// --- Single point upsert ---
List<Float> vector = getEmbedding("Apache Kafka is a distributed event log");
// vector = [0.12f, -0.84f, 0.37f, ...] — 1536 floats from your embedding model

client.upsertAsync("articles", List.of(
    PointStruct.newBuilder()
        .setId(PointIdFactory.id(1L))                   // integer ID
        .setVectors(VectorsFactory.vectors(vector))
        .putAllPayload(Map.of(
            "title",    ValueFactory.value("Kafka Replication Guide"),
            "category", ValueFactory.value("distributed-systems"),
            "year",     ValueFactory.value(2024),
            "url",      ValueFactory.value("https://example.com/kafka-replication")
        ))
        .build()
)).get();

// --- UUID as ID (alternative to integer) ---
client.upsertAsync("articles", List.of(
    PointStruct.newBuilder()
        .setId(PointIdFactory.id(UUID.randomUUID()))    // UUID ID
        .setVectors(VectorsFactory.vectors(vector))
        .putAllPayload(Map.of("title", ValueFactory.value("My Article")))
        .build()
)).get();

// --- Batch upsert (efficient for bulk loading) ---
List<PointStruct> points = new ArrayList<>();

for (int i = 0; i < documents.size(); i++) {
    List<Float> embedding = getEmbedding(documents.get(i));

    points.add(PointStruct.newBuilder()
        .setId(PointIdFactory.id((long) i))
        .setVectors(VectorsFactory.vectors(embedding))
        .putAllPayload(Map.of(
            "text",     ValueFactory.value(documents.get(i)),
            "source",   ValueFactory.value("internal-docs"),
            "page",     ValueFactory.value(i + 1)
        ))
        .build());
}

// Upsert all at once — much faster than one-by-one
client.upsertAsync("articles", points).get();
```

> **Note**: `upsert` = insert if not exists, update if ID already exists. Safe to call multiple times.

---

### Search Vectors

Pass a **query vector** (embed your search text first) and get back the top-K most similar points with scores.

```java
import io.qdrant.client.grpc.Points.*;

// Step 1: embed your search query using the SAME model used during indexing
List<Float> queryVector = getEmbedding("how does Kafka replication work?");

// Step 2: search
List<ScoredPoint> results = client.searchAsync(
    SearchPoints.newBuilder()
        .setCollectionName("articles")
        .addAllVector(queryVector)
        .setLimit(5)                           // return top 5 results
        .setWithPayload(WithPayloadSelector
            .newBuilder().setEnable(true).build())
        .build()
).get();

// Step 3: use results
for (ScoredPoint point : results) {
    System.out.printf("Score: %.4f | ID: %s | Title: %s%n",
        point.getScore(),
        point.getId().getNum(),
        point.getPayloadMap().get("title").getStringValue()
    );
}

// Example output:
// Score: 0.9421 | ID: 1 | Title: Kafka Replication Guide
// Score: 0.8876 | ID: 7 | Title: Understanding ISR in Kafka
// Score: 0.8102 | ID: 3 | Title: Distributed Systems Patterns
// Score: 0.7654 | ID: 12 | Title: Leader Election in Raft
// Score: 0.7201 | ID: 5 | Title: Fault Tolerance in Kafka
```

**Score interpretation:**
- Cosine score `1.0` = identical vectors
- Cosine score `0.9+` = very high similarity
- Cosine score `0.7–0.9` = good similarity
- Cosine score `< 0.5` = low relevance

---

### Filtered Search

Combine **vector similarity** with **metadata filters** — find the most similar vectors, but only within a specific subset of your data.

```java
import io.qdrant.client.ConditionFactory;
import static io.qdrant.client.ConditionFactory.*;

List<Float> queryVector = getEmbedding("replication and fault tolerance");

List<ScoredPoint> results = client.searchAsync(
    SearchPoints.newBuilder()
        .setCollectionName("articles")
        .addAllVector(queryVector)
        .setLimit(5)
        // Filter: category = "distributed-systems" AND year >= 2023
        .setFilter(Filter.newBuilder()
            .addMust(matchKeyword("category", "distributed-systems"))
            .addMust(range("year",
                Range.newBuilder().setGte(2023).build()))
            .build())
        .setWithPayload(WithPayloadSelector
            .newBuilder().setEnable(true).build())
        .build()
).get();
```

**All available filter conditions:**

```java
// Exact match (string)
matchKeyword("category", "distributed-systems")

// Any value match (string, int, bool)
match("status", "published")
match("active", true)

// Numeric range
range("year", Range.newBuilder().setGte(2023).setLte(2025).build())
range("score", Range.newBuilder().setGt(0.8).build())

// Filter by specific IDs
hasId(PointIdFactory.id(1L), PointIdFactory.id(2L))

// Field is null / missing
isNull("subtitle")

// Combine conditions:
Filter.newBuilder()
    .addMust(...)       // AND — all must be true
    .addShould(...)     // OR — at least one must be true
    .addMustNot(...)    // NOT — must not be true
    .build()
```

---

### Delete & Update

```java
// Delete a single point by ID
client.deleteAsync("articles",
    List.of(PointIdFactory.id(1L))
).get();

// Delete multiple points by IDs
client.deleteAsync("articles",
    List.of(
        PointIdFactory.id(1L),
        PointIdFactory.id(2L),
        PointIdFactory.id(3L)
    )
).get();

// Delete all points matching a filter
client.deleteAsync("articles",
    Filter.newBuilder()
        .addMust(matchKeyword("status", "outdated"))
        .build()
).get();

// Update (overwrite) payload fields on an existing point
client.setPayloadAsync("articles",
    Map.of(
        "year",   ValueFactory.value(2025),
        "status", ValueFactory.value("updated")
    ),
    List.of(PointIdFactory.id(1L)),
    null, null
).get();

// Remove specific payload fields
client.deletePayloadAsync("articles",
    List.of("old_field", "deprecated_tag"),
    List.of(PointIdFactory.id(1L)),
    null, null
).get();

// Drop the entire collection (irreversible!)
client.deleteCollectionAsync("articles").get();

// Retrieve a point by ID
List<RetrievedPoint> points = client.retrieveAsync(
    "articles",
    List.of(PointIdFactory.id(1L)),
    true  // withPayload
).get();
```

---

## RAG Pattern (Retrieval-Augmented Generation)

RAG is the most common real-world use case for vector databases. The idea: instead of asking an LLM to answer from memory, you first **retrieve relevant context** from your own documents using a vector DB, then pass that context to the LLM.

```
INDEXING PHASE (run once)
─────────────────────────
Your docs (PDFs, articles, wikis)
    │
    ▼
Split into chunks (256–512 tokens each)
    │
    ▼
Embed each chunk → vector
    │
    ▼
Store in Vector DB

QUERY PHASE (every user request)
─────────────────────────────────
User question: "How does ISR work in Kafka?"
    │
    ▼
Embed the question → query vector
    │
    ▼
Vector DB similarity search → top-K relevant chunks
    │
    ▼
Build LLM prompt:
    "Answer using this context: [chunk1] [chunk2] [chunk3]
     Question: How does ISR work in Kafka?"
    │
    ▼
LLM (GPT-4 / Claude / Gemini) generates answer
```

### Why RAG instead of just asking the LLM?

| Without RAG | With RAG |
|-------------|----------|
| LLM may hallucinate | Answers grounded in your documents |
| LLM knowledge has a cutoff date | Always uses your latest docs |
| Cannot use private/internal docs | Works with any private data |
| Context window has size limits | Only relevant chunks are sent |

### Chunking strategy

```java
// Good chunking rules:
// - Chunk size: 256–512 tokens (sweet spot for most models)
// - Overlap: 50–100 tokens between consecutive chunks
//   (prevents losing context at chunk boundaries)
// - Too small: loses context, lower relevance scores
// - Too large: dilutes relevance, wastes context window

// Example: split a document into overlapping chunks
public List<String> chunkDocument(String text, int chunkSize, int overlap) {
    List<String> chunks = new ArrayList<>();
    String[] words = text.split("\\s+");
    int start = 0;
    while (start < words.length) {
        int end = Math.min(start + chunkSize, words.length);
        chunks.add(String.join(" ", Arrays.copyOfRange(words, start, end)));
        start += (chunkSize - overlap);  // slide with overlap
    }
    return chunks;
}
```

---

## LangChain4j Integration

LangChain4j wires embeddings + vector DB + LLM together with minimal boilerplate — the recommended way to build RAG in Java.

**Maven dependency:**

```xml
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-qdrant</artifactId>
    <version>0.31.0</version>
</dependency>
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-open-ai</artifactId>
    <version>0.31.0</version>
</dependency>
```

**Full RAG setup — indexing:**

```java
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;

// 1. Connect to vector DB
EmbeddingStore<TextSegment> store = QdrantEmbeddingStore.builder()
    .host("localhost")
    .port(6334)
    .collectionName("my-knowledge-base")
    .build();

// 2. Choose embedding model
EmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
    .apiKey(System.getenv("OPENAI_API_KEY"))
    .modelName("text-embedding-3-small")  // 1536 dims
    .build();

// 3. Load and index documents
List<Document> documents = FileSystemDocumentLoader.loadDocuments("./docs");

EmbeddingStoreIngestor.builder()
    .documentSplitter(DocumentSplitters.recursive(400, 50))  // chunk 400 tokens, 50 overlap
    .embeddingModel(embeddingModel)
    .embeddingStore(store)
    .build()
    .ingest(documents);
```

**Full RAG setup — querying:**

```java
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;

// 1. Chat model (the LLM that generates answers)
ChatLanguageModel chatModel = OpenAiChatModel.builder()
    .apiKey(System.getenv("OPENAI_API_KEY"))
    .modelName("gpt-4o-mini")
    .build();

// 2. Retriever — searches vector DB for relevant context
EmbeddingStoreContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
    .embeddingStore(store)
    .embeddingModel(embeddingModel)
    .maxResults(5)         // retrieve top 5 chunks
    .minScore(0.6)         // only include if similarity >= 0.6
    .build();

// 3. Define an AI service interface
interface KnowledgeAssistant {
    String answer(String question);
}

// 4. Wire it all together
KnowledgeAssistant assistant = AiServices.builder(KnowledgeAssistant.class)
    .chatLanguageModel(chatModel)
    .contentRetriever(retriever)
    .build();

// 5. Ask questions — RAG happens automatically
String answer = assistant.answer("How does ISR work in Kafka?");
System.out.println(answer);
// "ISR (In-Sync Replicas) is the set of replicas that are fully caught up
//  with the partition leader. When acks=all is set, the leader waits for
//  all ISR members to confirm before acknowledging the producer..."
```

---

## Key Concepts to Remember

### Embedding model rules
- You **must** use the same model for indexing and querying — mixing models breaks similarity scores
- Dimensions are fixed per model: OpenAI small = 1536, large = 3072, MiniLM = 384
- Free option: `sentence-transformers/all-MiniLM-L6-v2` runs locally, 384 dims, great quality

### Distance metric selection
- **Cosine** for all text/NLP → measures angle (ignores magnitude)
- **Dot product** for normalized vectors → fastest, same as cosine when normalized
- **Euclidean** for images / spatial data → measures straight-line distance

### HNSW index
- Qdrant builds this automatically when you create a collection
- It's a multi-layer graph enabling sub-millisecond search at millions of vectors
- No manual tuning needed for local development

### Chunk size for RAG
- Sweet spot: **256–512 tokens** per chunk
- Always overlap chunks by 50–100 tokens to preserve context at boundaries
- Smaller chunks = more precise retrieval but less context
- Larger chunks = more context but diluted relevance score

### Vector DB vs traditional DB
| Traditional DB | Vector DB |
|----------------|-----------|
| Exact match queries | Approximate similarity queries |
| `WHERE id = 42` | "Find 5 most similar to X" |
| Structured, typed schema | Flexible metadata (payload) |
| Fast at exact lookups | Fast at similarity search |
| Poor at semantic search | Designed for semantic search |

---

## Quick Reference

### Docker — start Qdrant locally

```bash
# Start Qdrant
docker run -p 6333:6333 -p 6334:6334 qdrant/qdrant

# With persistent storage (data survives container restart)
docker run -p 6333:6333 -p 6334:6334 \
  -v $(pwd)/qdrant_storage:/qdrant/storage \
  qdrant/qdrant

# Open dashboard in browser
# http://localhost:6333/dashboard
```

### Common operations cheatsheet

```java
// Create collection
client.createCollectionAsync("name", VectorsConfig.newBuilder()
    .setParams(VectorParams.newBuilder().setSize(1536).setDistance(Distance.Cosine).build())
    .build()).get();

// Upsert a point
client.upsertAsync("name", List.of(
    PointStruct.newBuilder()
        .setId(PointIdFactory.id(1L))
        .setVectors(VectorsFactory.vectors(vector))
        .putAllPayload(Map.of("key", ValueFactory.value("value")))
        .build()
)).get();

// Search top-5
List<ScoredPoint> results = client.searchAsync(SearchPoints.newBuilder()
    .setCollectionName("name")
    .addAllVector(queryVector)
    .setLimit(5)
    .setWithPayload(WithPayloadSelector.newBuilder().setEnable(true).build())
    .build()).get();

// Delete by ID
client.deleteAsync("name", List.of(PointIdFactory.id(1L))).get();

// Drop collection
client.deleteCollectionAsync("name").get();

// List collections
List<String> cols = client.listCollectionsAsync().get();

// Count vectors in collection
CollectionInfo info = client.getCollectionInfoAsync("name").get();
long count = info.getVectorsCount();
```

### Embedding models comparison

| Model | Dimensions | Speed | Quality | Cost |
|-------|-----------|-------|---------|------|
| `text-embedding-3-small` | 1536 | Fast | Very good | Paid (OpenAI) |
| `text-embedding-3-large` | 3072 | Medium | Best | Paid (OpenAI) |
| `all-MiniLM-L6-v2` | 384 | Very fast | Good | Free (local) |
| `all-mpnet-base-v2` | 768 | Medium | Great | Free (local) |
| `text-embedding-004` | 768 | Fast | Very good | Paid (Google) |

---

> **Further reading**
> - Qdrant documentation: https://qdrant.tech/documentation/
> - Qdrant Java client: https://github.com/qdrant/java-client
> - LangChain4j docs: https://docs.langchain4j.dev/
> - Sentence Transformers: https://www.sbert.net/
