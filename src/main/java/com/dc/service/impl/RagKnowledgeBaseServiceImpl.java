package com.dc.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.dc.entity.RagKnowledgeBase;
import com.dc.service.QdrantCollectionService;
import com.dc.service.RagKnowledgeBaseService;
import com.dc.mapper.RagKnowledgeBaseMapper;
import com.dc.vo.KnowledgeBaseCreateRequest;
import com.dc.vo.KnowledgeBaseVO;
import io.qdrant.client.QdrantClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author duan
* @description 针对表【rag_knowledge_base(知识库)】的数据库操作Service实现
* @createDate 2026-12-11 11:37:56
*/
@Service
@Slf4j
public class RagKnowledgeBaseServiceImpl extends ServiceImpl<RagKnowledgeBaseMapper, RagKnowledgeBase>
    implements RagKnowledgeBaseService{

    @Value("${app.embedding.dimensions:1024}")
    int dimensions;

    @Autowired
    private  RagKnowledgeBaseMapper ragKnowledgeBaseMapper;

    @Autowired

    private QdrantCollectionService qdrantCollectionService;

    @Override
    public KnowledgeBaseVO create(KnowledgeBaseCreateRequest request) {
        try {
            RagKnowledgeBase base = new RagKnowledgeBase();

            base.setName(request.getName());
            base.setDescription(request.getDescription());
            base.setStatus("ACTIVE");
            base.setCreatedAt(new Date());
            base.setUpdatedAt(new Date());
            int insert = ragKnowledgeBaseMapper.insert(base);
            log.info("create insert={}", JSONObject.toJSONString(base));

            KnowledgeBaseVO knowledgeBaseVO = new KnowledgeBaseVO();
            knowledgeBaseVO.setId(insert+"");
            knowledgeBaseVO.setName(base.getName());
            knowledgeBaseVO.setDescription(base.getDescription());
            qdrantCollectionService.createIfAbsent(request.getName(),dimensions);


            return knowledgeBaseVO;
        } catch (Exception e) {
            log.error("create error={}",e);
        }
        return null;
    }

    @Override
    public List<KnowledgeBaseVO> lists() {
        List<RagKnowledgeBase> list = this.list();
        List<KnowledgeBaseVO> collect = list.stream().map(p -> {
            KnowledgeBaseVO vo = new KnowledgeBaseVO();
            vo.setId(p.getId() + "");
            vo.setName(p.getName());
            vo.setDescription(p.getDescription());
            return vo;
        }).collect(Collectors.toList());
        return collect;

    }

    @Override
    public RagKnowledgeBase findNameById(long id) {
        return ragKnowledgeBaseMapper.selectById(id);
    }
}




