package com.dc.controller;

import com.dc.service.RagChunkService;
import com.dc.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/chunks")
public class ChunkController {

    @Autowired
    private RagChunkService ragChunkService;

    /**
     * 预览文本切块结果。
     * <p>实现步骤：校验非空文本、chunkSize 和 overlap（0 <= overlap < chunkSize）；fixed 按 Unicode 码点滑动切分，paragraph 按空行分段后逐段切分。返回有序切片供前端编辑，不写 MySQL、不调用 Ollama。</p>
     *
     * @param request 原文、切块策略、大小及重叠字符数
     * @return 切片内容列表
     */
    @PostMapping("/preview")
    public ApiResponse<List<ChunkContentVO>> preview(@RequestBody ChunkPreviewRequest request) {

        List<ChunkContentVO> list =  ragChunkService.preview(request);
        return new ApiResponse<>(0, "成功", list);
    }

    /**
     * 修改已有切片的正文。
     * <p>实现步骤：校验正文非空及长度限制；事务内按知识库、文档顺序加锁，禁止 INDEXING/DELETING 时修改，保存正文并将切片置 PENDING、文档置 DRAFT。后续重新索引复用 vector_id；检索须排除未就绪文档。</p>
     *
     * @param id 切片自增主键
     * @param request 修改后的切片正文
     * @return 修改后的切片信息
     */
    @PutMapping("/{id}")
    public ApiResponse<ChunkVO> update(@PathVariable("id") Long id, @RequestBody ChunkUpdateRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", new ChunkVO());
    }

    /**
     * 删除指定切片。
     * <p>实现步骤：校验切片及所属文档，按知识库、文档顺序加锁并阻止并发索引；使文档不可检索，按 vector_id 幂等删除 Qdrant point，再删除 MySQL 切片。保留其他 chunk_index，失败允许重试。</p>
     *
     * @param id 切片自增主键
     * @return 删除结果，成功时 data 为 null
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
