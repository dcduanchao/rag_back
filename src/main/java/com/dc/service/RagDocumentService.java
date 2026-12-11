package com.dc.service;

import com.dc.entity.RagDocument;
import com.baomidou.mybatisplus.spring.service.IService;
import com.dc.vo.ChunkVO;
import com.dc.vo.DocumentCreateRequest;
import com.dc.vo.DocumentVO;

import java.util.List;

/**
* @author duan
* @description 针对表【rag_document(知识库文档)】的数据库操作Service
* @createDate 2026-12-11 11:37:56
*/
public interface RagDocumentService extends IService<RagDocument> {

    List<DocumentVO> finByKnowledgeBaseId(Long knowledgeBaseId);

    DocumentVO create(DocumentCreateRequest request);

    List<ChunkVO> listChunks(Long id);

    DocumentVO index(Long id);
}
