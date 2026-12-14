package com.dc.controller;

import com.dc.entity.RagKnowledgeBase;
import com.dc.service.KnowledgeVectorStores;
import com.dc.service.RagKnowledgeBaseService;
import com.dc.vo.*;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Points;
import kotlin.reflect.jvm.internal.impl.metadata.ProtoBuf;
import kotlin.reflect.jvm.internal.impl.protobuf.MessageLite;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/retrieval")
public class RetrievalController {

    @Autowired
    private OllamaEmbeddingModel ollamaEmbeddingModel;
    
    @Autowired
    private RagKnowledgeBaseService ragKnowledgeBaseService;

    @Autowired
    private OllamaEmbeddingOptions ollamaEmbeddingOptions;

    @Autowired

    private QdrantClient qdrantClient;

    @Autowired
    private KnowledgeVectorStores knowledgeVectorStores;

    /**
     * 执行知识库向量相似度检索。
     * <p>实现步骤：校验知识库、问题、TopK（1~50）和阈值（0~1）；使用 Spring AI/Qdrant 按 knowledge_base_id 过滤并执行向量检索，再批量回查 MySQL，排除非 ACTIVE 知识库及非 READY 文档/切片，补充文档名称、正文和相似度，降序裁剪 TopK。无命中返回空列表。</p>
     *
     * @param request 知识库 ID、问题、TopK 和相似度阈值
     * @return 按相似度排序的召回结果
     */
    @PostMapping("/search")
    public ApiResponse<List<RetrievalHitVO>> search(@RequestBody RetrievalRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        RagKnowledgeBase nameById = ragKnowledgeBaseService.findNameById(Long.parseLong(request.getKnowledgeBaseId()));
        String name = nameById.getName();
        String query = request.getQuery();
        Integer topK = request.getTopK();
        Double threshold = request.getThreshold();

//        QdrantVectorStore vectorStore =
//                QdrantVectorStore.builder(qdrantClient, ollamaEmbeddingModel)
//                        .collectionName(name)
//                        .initializeSchema(false)
//                        .batchingStrategy(new TokenCountBatchingStrategy())
//                        .build();

        QdrantVectorStore vectorStore = knowledgeVectorStores.get(name);
//        Filter.Expression skuFilter = new FilterExpressionBuilder()
//                .eq("sku", "AC-1001")
//                .build();

        SearchRequest searchRequest = SearchRequest.builder().query(query)
                .topK(topK)
                .similarityThreshold(threshold)
//                .filterExpression(skuFilter)
                .build();
        List<Document> documents = vectorStore.doSimilaritySearch(searchRequest);

        List<RetrievalHitVO> collect = documents.stream().map(p -> {
            RetrievalHitVO vo = new RetrievalHitVO();
            Map<String, Object> metadata = p.getMetadata();
            vo.setId(p.getId());
            vo.setDocumentId(metadata.get("document_id").toString());
            vo.setKnowledgeBaseId(request.getKnowledgeBaseId());
            vo.setChunkIndex(Integer.parseInt(metadata.get("chunk_index").toString()));
            vo.setContent(p.getText());
            vo.setIndexStatus("READY");
            vo.setDocumentName(metadata.get("document_name").toString());
            vo.setScore(p.getScore());
            return  vo;

        }).collect(Collectors.toList());
        return new ApiResponse<>(0, "成功", collect);
    }
}
