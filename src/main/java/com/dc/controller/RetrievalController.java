package com.dc.controller;

import com.dc.service.RagRetrievalService;
import com.dc.vo.ApiResponse;
import com.dc.vo.RetrievalHitVO;
import com.dc.vo.RetrievalRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/retrieval")
@RequiredArgsConstructor
public class RetrievalController {

    private final RagRetrievalService retrieval;

    @PostMapping("/search")
    public ApiResponse<List<RetrievalHitVO>> search(@RequestBody RetrievalRequest request) {
        try {
            return new ApiResponse<>(0, "成功", retrieval.search(request));
        } catch (IllegalArgumentException invalid) {
            return new ApiResponse<>(400, invalid.getMessage(), List.of());
        }
    }
}
