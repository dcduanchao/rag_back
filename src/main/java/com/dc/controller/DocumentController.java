package com.dc.controller;

import com.dc.vo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    @GetMapping
    public ApiResponse<List<DocumentVO>> list(@RequestParam("knowledgeBaseId") Long knowledgeBaseId) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }

    @PostMapping
    public ApiResponse<DocumentVO> create(@RequestBody DocumentCreateRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", new DocumentVO());
    }

    @GetMapping("/{id}/chunks")
    public ApiResponse<List<ChunkVO>> listChunks(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }

    @PostMapping("/{id}/index")
    public ApiResponse<DocumentVO> index(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", new DocumentVO());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
