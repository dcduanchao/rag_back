package com.dc.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.dc.entity.RagChunk;
import com.dc.service.RagChunkService;
import com.dc.mapper.RagChunkMapper;
import com.dc.vo.ChunkContentVO;
import com.dc.vo.ChunkPreviewRequest;
import com.knuddels.jtokkit.api.EncodingType;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
* @author duan
* @description 针对表【rag_chunk(文档切片)】的数据库操作Service实现
* @createDate 2026-12-11 11:37:56
*/
@Service
public class RagChunkServiceImpl extends ServiceImpl<RagChunkMapper, RagChunk>
    implements RagChunkService{

    @Autowired
    private OllamaEmbeddingModel ollamaEmbeddingModel;

    @Override
    public List<ChunkContentVO> preview(ChunkPreviewRequest request) {
        Integer chunkSize = request.getChunkSize();
        Document document = new Document(request.getContent());
//        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
//                .withChunkSize(chunkSize)
//                .withChunkOverlap(request.getOverlap())
//                .withEncodingType(EncodingType.CL100K_BASE)
//                .build();
//        List<Document> apply = tokenTextSplitter.apply(Arrays.asList(document));

//        EmbeddingRequest embeddingRequest = new EmbeddingRequest();
//        ollamaEmbeddingModel.call(embeddingRequest)


    }
}




