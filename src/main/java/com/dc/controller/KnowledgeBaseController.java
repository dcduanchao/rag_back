package com.dc.controller;

import com.dc.vo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/knowledge-bases")
public class KnowledgeBaseController {

    @GetMapping
    public ApiResponse<List<KnowledgeBaseVO>> list() {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }

    @PostMapping
    public ApiResponse<KnowledgeBaseVO> create(@RequestBody KnowledgeBaseCreateRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", new KnowledgeBaseVO());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
