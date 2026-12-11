package com.dc.controller;

import com.dc.vo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/chunks")
public class ChunkController {

    @PostMapping("/preview")
    public ApiResponse<List<ChunkContentVO>> preview(@RequestBody ChunkPreviewRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }

    @PutMapping("/{id}")
    public ApiResponse<ChunkVO> update(@PathVariable("id") Long id, @RequestBody ChunkUpdateRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", new ChunkVO());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", null);
    }
}
