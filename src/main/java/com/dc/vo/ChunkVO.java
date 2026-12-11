package com.dc.vo;

import lombok.Data;

import java.util.Map;

@Data
public class ChunkVO {
    /** 切片 ID */
    private String id;

    /** 文档 ID */
    private String documentId;

    /** 知识库 ID */
    private String knowledgeBaseId;

    /** 从 0 开始的顺序 */
    private Integer chunkIndex;

    /** 切片正文 */
    private String content;

    /** PENDING / READY / FAILED */
    private String indexStatus;

    private Map<String, Object> metadata;
}
