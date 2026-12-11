package com.dc.controller;

import com.dc.service.RagKnowledgeBaseService;
import com.dc.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/knowledge-bases")
@Slf4j
public class KnowledgeBaseController {

    @Autowired
    private RagKnowledgeBaseService ragKnowledgeBaseService;

    /**
     * 查询知识库列表。
     * <p>实现步骤：使用 MyBatis-Plus 查询 ACTIVE 知识库，按创建时间排序；将实体转换为 VO，Long ID 转为十进制字符串。无数据返回空列表。</p>
     *
     * @return 知识库列表
     */
    @GetMapping
    public ApiResponse<List<KnowledgeBaseVO>> list() {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        List<KnowledgeBaseVO> list = ragKnowledgeBaseService.lists();
        return new ApiResponse<>(0, "接口暂未实现", list);
    }

    /**
     * 创建知识库。
     * <p>实现步骤：校验名称非空且不超过128字符、描述不超过512字符；保存 ACTIVE 知识库，自增 ID 由 MySQL 回填；转换为 VO。不调用向量数据库。</p>
     *
     * @param request 知识库名称及描述
     * @return 新建知识库信息
     */
    @PostMapping
    public ApiResponse<KnowledgeBaseVO> create(@RequestBody KnowledgeBaseCreateRequest request) {

        try {
            KnowledgeBaseVO knowledgeBaseVO = ragKnowledgeBaseService.create(request);
            return new ApiResponse<>(0, "接口暂未实现", knowledgeBaseVO);
        } catch (Exception e) {
           log.error("Knowledge create error={}",e);
        }
        return new ApiResponse<>(501, "接口暂未实现", new KnowledgeBaseVO());
    }

    /**
     * 删除知识库及其关联数据。
     * <p>实现步骤：事务内锁定知识库，检查无活跃索引任务并标记 DELETING，禁止新增和检索；事务外清理 Qdrant 中该知识库的向量，成功后事务内按切片、文档、知识库顺序删除。失败保留状态供重试，不依赖外键级联。</p>
     *
     * @param id 知识库自增主键
     * @return 删除结果，成功时 data 为 null
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        boolean b = ragKnowledgeBaseService.removeById(id);
        if(b){
            return new ApiResponse<>(0, "删除成功", null);
        }
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
