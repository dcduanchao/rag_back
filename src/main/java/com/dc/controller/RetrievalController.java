package com.dc.controller;

import com.dc.vo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** V1 接口骨架，暂未实现业务逻辑。 */
@RestController
@RequestMapping("/api/v1/retrieval")
public class RetrievalController {

    @PostMapping("/search")
    public ApiResponse<List<RetrievalHitVO>> search(@RequestBody RetrievalRequest request) {
        // TODO: 实现业务逻辑后，将 code 改为 0。
        return new ApiResponse<>(501, "接口暂未实现", List.of());
    }
}
