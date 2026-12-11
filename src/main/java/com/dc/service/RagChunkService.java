package com.dc.service;

import com.dc.entity.RagChunk;
import com.baomidou.mybatisplus.spring.service.IService;
import com.dc.vo.ChunkContentVO;
import com.dc.vo.ChunkPreviewRequest;

import java.util.List;

/**
* @author duan
* @description 针对表【rag_chunk(文档切片)】的数据库操作Service
* @createDate 2026-12-11 11:37:56
*/
public interface RagChunkService extends IService<RagChunk> {

    List<ChunkContentVO> preview(ChunkPreviewRequest request);
}
