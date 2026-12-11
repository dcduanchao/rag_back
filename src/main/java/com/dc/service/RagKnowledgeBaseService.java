package com.dc.service;

import com.dc.entity.RagKnowledgeBase;
import com.baomidou.mybatisplus.spring.service.IService;
import com.dc.vo.KnowledgeBaseCreateRequest;
import com.dc.vo.KnowledgeBaseVO;

import java.util.List;

/**
* @author duan
* @description 针对表【rag_knowledge_base(知识库)】的数据库操作Service
* @createDate 2026-12-11 11:37:56
*/
public interface RagKnowledgeBaseService extends IService<RagKnowledgeBase> {

    KnowledgeBaseVO create(KnowledgeBaseCreateRequest request);

    List<KnowledgeBaseVO> lists();

    RagKnowledgeBase findNameById(long id);
}
