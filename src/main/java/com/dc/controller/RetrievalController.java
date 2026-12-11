package com.dc.controller;

import com.dc.vo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/retrieval")
public class RetrievalController {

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
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }
}
