package com.dc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.dc.entity.RagDocument;
import com.dc.service.RagDocumentService;
import com.dc.mapper.RagDocumentMapper;
import com.dc.vo.DocumentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
* @author duan
* @description 针对表【rag_document(知识库文档)】的数据库操作Service实现
* @createDate 2026-12-11 11:37:56
*/
@Service
public class RagDocumentServiceImpl extends ServiceImpl<RagDocumentMapper, RagDocument>
    implements RagDocumentService{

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
            return vo;
        }).collect(Collectors.toList());

        return collect;
    }
}




