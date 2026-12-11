package com.dc.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.dc.entity.RagChunk;
import com.dc.entity.RagDocument;
import com.dc.entity.RagKnowledgeBase;
import com.dc.enums.DocumentStatusEnum;
import com.dc.mapper.RagDocumentMapper;
import com.dc.service.RagChunkService;
import com.dc.service.RagDocumentService;
import com.dc.service.RagKnowledgeBaseService;
import com.dc.vo.ChunkVO;
import com.dc.vo.DocumentCreateRequest;
import com.dc.vo.DocumentVO;
import com.knuddels.jtokkit.api.EncodingType;
import com.openai.services.blocking.evals.RunService;
import io.qdrant.client.QdrantClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
* @author duan
* @description 针对表【rag_document(知识库文档)】的数据库操作Service实现
* @createDate 2026-12-11 11:37:56
*/
@Slf4j
@Service
public class RagDocumentServiceImpl extends ServiceImpl<RagDocumentMapper, RagDocument>
    implements RagDocumentService{

    @Autowired
    private OllamaEmbeddingModel ollamaEmbeddingModel;

    @Autowired
    private QdrantClient qdrantClient;

    @Autowired
    @Qualifier("ragPoolConfigTask")
    private ThreadPoolTaskExecutor ragPoolConfigTask;

    @Autowired
    private RagKnowledgeBaseService ragKnowledgeBaseService;

    @Autowired
    private RagChunkService RagChunkService;

    @Autowired
    private  RagDocumentMapper  ragDocumentMapper;

    /**
     * 查询指定知识库的文档列表。
     * <p>实现步骤：验证知识库存在，按 knowledge_base_id 查询文档并按创建时间倒序排列，返回文档名称及索引状态；不返回大段原文。</p>
     *
     * @param knowledgeBaseId 知识库自增主键
     * @return 文档列表，无数据返回空列表
     */
    @Override
    public List<DocumentVO> finByKnowledgeBaseId(Long knowledgeBaseId) {
        LambdaQueryWrapper<RagDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RagDocument::getKnowledgeBaseId,knowledgeBaseId);
        wrapper.orderByDesc(RagDocument::getCreatedAt);
        List<RagDocument> list = this.list(wrapper);
        List<DocumentVO> collect = list.stream().map(p -> {
            DocumentVO vo = new DocumentVO();
            BeanUtils.copyProperties(p, vo);
            vo.setId(p.getId() + "");
            vo.setKnowledgeBaseId(p.getKnowledgeBaseId()+"");
            return vo;
        }).collect(Collectors.toList());

        return collect;
    }

    @Override
    public DocumentVO create(DocumentCreateRequest request) {
        try {
            String name = request.getName();
            String content = request.getContent();
            Integer overlap = request.getOverlap();
            String strategy = request.getStrategy();
            Integer chunkSize = request.getChunkSize();


//            String knowledgeBaseId = request.getKnowledgeBaseId();
//            RagKnowledgeBase ragKnowledgeBase = ragKnowledgeBaseService.findNameById(Long.parseLong(knowledgeBaseId));
//            if(null==ragKnowledgeBase || !ragKnowledgeBase.getStatus().equals("ACTIVE")){
//                log.info("create 未查找到知识库");
//                return null;
//            }

            RagDocument ragDocument = new RagDocument();
            ragDocument.setKnowledgeBaseId(Long.parseLong(request.getKnowledgeBaseId()));
            ragDocument.setName(name);
            ragDocument.setStrategy(strategy);
            ragDocument.setChunkSize(chunkSize);
            ragDocument.setOverlap(overlap);
            ragDocument.setStatus(DocumentStatusEnum.DRAFT.getCode());
            ragDocument.setCreatedAt(new Date());
            ragDocument.setUpdatedAt(new Date());
            ragDocument.setContent(content);
            ragDocument.setErrorMessage("");
            boolean save = this.save(ragDocument);
            log.info("create id={},{}",name,ragDocument.getId());
            if(save){
                DocumentVO vo = new DocumentVO();
                BeanUtils.copyProperties(ragDocument,vo);
                vo.setId(ragDocument.getId()+"");
//                dealVectorStore(request,ragDocument.getId(),ragKnowledgeBase.getName());
                return vo;
            }
        } catch (Exception e) {
            log.error("create error={}",e);
        }

        return null;


    }

    @Override
    public List<ChunkVO> listChunks(Long id) {
        RagDocument ragDocument = ragDocumentMapper.selectById(id);
        if(null==ragDocument){
            return  new ArrayList<>();
        }
        List<RagChunk> chunks = RagChunkService.lambdaQuery()
                .eq(RagChunk::getDocumentId, id)
                .orderByAsc(RagChunk::getChunkIndex)
                .list();

        List<ChunkVO> collect = chunks.stream().map(p -> {
            ChunkVO chunkVO = new ChunkVO();
            chunkVO.setId(p.getId() + "");
            chunkVO.setDocumentId(id + "");
            chunkVO.setKnowledgeBaseId(ragDocument.getKnowledgeBaseId() + "");
            chunkVO.setChunkIndex(p.getChunkIndex());
            chunkVO.setContent(p.getContent());
            chunkVO.setIndexStatus(p.getIndexStatus());
            String metadata = p.getMetadata();
            Map<String, Object> stringObjectMap = JSON.parseObject(metadata, new TypeReference<Map<String, Object>>() {});
            chunkVO.setMetadata(stringObjectMap);
            return chunkVO;
        }).collect(Collectors.toList());

        return collect;

    }

    @Override
    public DocumentVO index(Long id) {

        RagDocument ragDocument = ragDocumentMapper.selectById(id);
        if(null==ragDocument || ragDocument.getStatus().equals(DocumentStatusEnum.DRAFT.getCode())){
            return  null;
        }
        Long knowledgeBaseId = ragDocument.getKnowledgeBaseId();
        RagKnowledgeBase ragKnowledgeBase = ragKnowledgeBaseService.findNameById(knowledgeBaseId);
        if(null==ragKnowledgeBase || !ragKnowledgeBase.getStatus().equals("ACTIVE")){
            log.info("create 未查找到知识库");
            return null;
        }
        dealVectorStore(ragDocument,ragDocument.getId(),ragKnowledgeBase.getName());
        LambdaUpdateWrapper<RagDocument> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RagDocument::getId,id);
        wrapper.set(RagDocument::getStatus,DocumentStatusEnum.INDEXING.getCode());
        this.update(wrapper);
        DocumentVO vo = new DocumentVO();
        vo.setId(""+id);
        vo.setKnowledgeBaseId(""+knowledgeBaseId);
        vo.setName(ragDocument.getName());
        vo.setStatus(DocumentStatusEnum.INDEXING.getCode());
        return vo;
    }

    private void dealVectorStore(RagDocument request,Long documentId,String ragKnowledgeName) {

        ragPoolConfigTask.submit(()->{
            LambdaUpdateWrapper<RagDocument> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(RagDocument::getId,documentId);

            Map<String, Object> metadata = new LinkedHashMap<>();
            metadata.put("document_name", request.getName() == null
                    ? "" : request.getName());
            metadata.put("document_id", documentId);
            metadata.put("knowledge_name", ragKnowledgeName);
            metadata.put("chunk_size", request.getChunkSize());
            metadata.put("chunk_overlap", request.getOverlap());
            try {
                Document document = new Document(request.getContent(),metadata);

                TokenTextSplitter tokenTextSplitter =TokenTextSplitter.builder()
                        .withChunkSize(request.getChunkSize())
                        .withChunkOverlap(request.getOverlap())
                        .withEncodingType(EncodingType.CL100K_BASE)
                        .build();
                List<Document> apply = tokenTextSplitter.apply(Arrays.asList(document));

                QdrantVectorStore vectorStore =
                        QdrantVectorStore.builder(qdrantClient, ollamaEmbeddingModel)
                                .collectionName(ragKnowledgeName)
                                .initializeSchema(false)
                                .batchingStrategy(new TokenCountBatchingStrategy())
                                .build();
                vectorStore.add(apply);
                //saveChunk
                saveChunk(apply,documentId,ragKnowledgeName);
                wrapper.set(RagDocument::getStatus,DocumentStatusEnum.READY.getCode());

            } catch (Exception e) {
                log.error("dealVectorStore error documentId ={},ragKnowledgeName={},{}",documentId,ragKnowledgeName,e);
                wrapper.set(RagDocument::getStatus,DocumentStatusEnum.FAILED.getCode());
            }
            this.update(wrapper);

        });

    }

    private void saveChunk(List<Document> apply, Long documentId, String ragKnowledgeName) {
        // 保存切片集合
        List<RagChunk> ragChunks = new ArrayList<>();
        for (int i = 0; i < apply.size(); i++) {
            Document doc = apply.get(i);
            // 1. 获取切片正文
            String content = doc.getText();
            // 2. 获取切片元数据
            Map<String, Object> metadata = doc.getMetadata();
            metadata.put("id",doc.getId());

            // 3. 构建MySQL切片实体
            RagChunk ragChunk = new RagChunk();
            ragChunk.setDocumentId(documentId);
            ragChunk.setChunkIndex(i);
            ragChunk.setContent(content);
            // 生成固定的Qdrant Point ID
            ragChunk.setVectorId(doc.getId());
            // 保存Metadata JSON
            ragChunk.setMetadata(JSON.toJSONString(metadata));
            ragChunk.setParentChunkId(metadata.get("parent_document_id").toString());
            // 等待向量索引
            ragChunk.setIndexStatus("READY");
            ragChunk.setCreatedAt(new Date());
            ragChunks.add(ragChunk);
        }

        if (!RagChunkService.saveBatch(ragChunks)) {
            throw new IllegalStateException("文档切片保存失败");
        }
    }
}




