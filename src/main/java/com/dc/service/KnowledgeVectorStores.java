package com.dc.service;

import io.qdrant.client.QdrantClient;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
@RequiredArgsConstructor
public class KnowledgeVectorStores {

    private final QdrantClient qdrantClient;
    private final OllamaEmbeddingModel ollamaEmbeddingModel;

    private final ConcurrentMap<String, QdrantVectorStore> stores =
            new ConcurrentHashMap<>();

    public QdrantVectorStore get(String collectionName) {
        return stores.computeIfAbsent(collectionName, name ->
                QdrantVectorStore.builder(qdrantClient, ollamaEmbeddingModel)
                        .collectionName(name)
                        .initializeSchema(false)
                        .batchingStrategy(new TokenCountBatchingStrategy())
                        .build());
    }

    public void evict(String collectionName) {
        stores.remove(collectionName);
    }
}