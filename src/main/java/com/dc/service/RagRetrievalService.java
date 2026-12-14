package com.dc.service;

import com.dc.entity.RagKnowledgeBase;
import com.dc.vo.RetrievalHitVO;
import com.dc.vo.RetrievalRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RagRetrievalService {

    private final RagKnowledgeBaseService knowledgeBases;
    private final KnowledgeVectorStores vectorStores;

    public List<RetrievalHitVO> search(RetrievalRequest request) {
        long knowledgeBaseId;
        try {
            knowledgeBaseId = Long.parseLong(request.getKnowledgeBaseId());
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException("知识库 ID 无效");
        }
        String query = request.getQuery();
        Integer topK = request.getTopK();
        Double threshold = request.getThreshold();
        if (knowledgeBaseId <= 0 || query == null || query.isBlank()
                || query.length() > 2000 || topK == null || topK < 1 || topK > 50
                || threshold == null || !Double.isFinite(threshold)
                || threshold < 0 || threshold > 1) {
            throw new IllegalArgumentException("请检查知识库 ID、问题（最多 2000 字符）、TopK（1~50）和阈值（0~1）");
        }

        RagKnowledgeBase knowledgeBase = knowledgeBases.findNameById(knowledgeBaseId);
        if (knowledgeBase == null || !"ACTIVE".equals(knowledgeBase.getStatus())) {
            throw new IllegalArgumentException("知识库不存在或不可用");
        }

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query.trim()).topK(topK).similarityThreshold(threshold).build();
        List<Document> documents = vectorStores.get(knowledgeBase.getName()).similaritySearch(searchRequest);
        return documents.stream()
                .filter(document -> document.getText() != null && !document.getText().isBlank())
                .map(document -> {
                    Map<String, Object> metadata = document.getMetadata();
                    RetrievalHitVO hit = new RetrievalHitVO();
                    hit.setId(document.getId());
                    hit.setKnowledgeBaseId(request.getKnowledgeBaseId());
                    hit.setDocumentId(String.valueOf(metadata.getOrDefault("document_id", "")));
                    hit.setDocumentName(String.valueOf(metadata.getOrDefault("document_name", "")));
                    Object index = metadata.get("chunk_index");
                    if (index != null) {
                        hit.setChunkIndex(Integer.parseInt(index.toString()));
                    }
                    hit.setContent(document.getText());
                    hit.setIndexStatus("READY");
                    hit.setScore(document.getScore());
                    return hit;
                }).toList();
    }
}
