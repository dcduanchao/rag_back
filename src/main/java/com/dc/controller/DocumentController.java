package com.dc.controller;

import com.dc.service.RagDocumentService;
import com.dc.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    @Autowired
    private RagDocumentService ragDocumentService;

    /**
     * 查询指定知识库的文档列表。
     * <p>实现步骤：验证知识库存在，按 knowledge_base_id 查询文档并按创建时间倒序排列，返回文档名称及索引状态；不返回大段原文。</p>
     *
     * @param knowledgeBaseId 知识库自增主键
     * @return 文档列表，无数据返回空列表
     */
    @GetMapping
    public ApiResponse<List<DocumentVO>> list(@RequestParam("knowledgeBaseId") Long knowledgeBaseId) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        List<DocumentVO> list = ragDocumentService.finByKnowledgeBaseId(knowledgeBaseId);
        return new ApiResponse<>(0, "成功", list);
    }

    /**
     * 保存原始文本及前端确认后的切片。
     * <p>实现步骤：校验知识库 ACTIVE、标题、原文、切块参数及切片内容；事务内先插入 DRAFT 文档取得自增 ID，再按数组顺序插入 PENDING 切片，每片生成独立 vector_id UUID。接受人工编辑结果，不重新切块或向量化。</p>
     *
     * @param request 知识库 ID、标题、原文、切块参数及切片列表
     * @return 新建文档信息
     */
    @PostMapping
    public ApiResponse<DocumentVO> create(@RequestBody DocumentCreateRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        DocumentVO vo =  ragDocumentService.create(request);
        return new ApiResponse<>(0, "成功",vo);
    }

    /**
     * 查询文档的切片列表。
     * <p>实现步骤：验证文档及所属知识库存在，按 document_id 查询切片，按 chunk_index 升序返回；通过文档补充 knowledgeBaseId，业务 ID 转字符串。</p>
     *
     * @param id 文档自增主键
     * @return 切片列表
     */
    @GetMapping("/{id}/chunks")
    public ApiResponse<List<ChunkVO>> listChunks(@PathVariable("id") Long id) {
        List<ChunkVO> list = ragDocumentService.listChunks(id);
        return new ApiResponse<>(0, "success", list);
    }

    /**
     * 构建或重新构建文档向量索引。
     * <p>实现步骤：事务内按知识库、文档顺序加锁，校验状态和非空切片，置 INDEXING 后提交；事务外分批调用 Spring AI VectorStore.add，复用持久化 vector_id，携带知识库、文档、切片 ID 元数据。全部成功后事务内置 READY；失败记录 FAILED，允许重试。</p>
     *
     * @param id 文档自增主键
     * @return 索引完成后的文档及状态
     */
    @PostMapping("/{id}/index")
    public ApiResponse<DocumentVO> index(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        DocumentVO vo =  ragDocumentService.index(id);
        if(null!=vo){
            return new ApiResponse<>(0, "成功", vo);
        }
        return new ApiResponse<>(501, "error", null);
    }

    /**
     * 删除文档及其切片。
     * <p>实现步骤：锁定所属知识库和文档，禁止与索引任务并发，标记 DELETING；事务外按 document_id 清理 Qdrant 向量，成功后事务内先删除切片再删除文档，失败保留可重试状态。</p>
     *
     * @param id 文档自增主键
     * @return 删除结果，成功时 data 为 null
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
