package com.dc.vo;

import lombok.Data;

@Data
public class RetrievalHitVO {
    /** 切片 ID */
    private String id;

    /** 文档 ID */
    private String documentId;

    /** 知识库 ID */
    private String knowledgeBaseId;

    /** 切片顺序 */
    private Integer chunkIndex;

    /** 切片正文 */
    private String content;

    /** 索引状态 */
    private String indexStatus;

    /** 文档名称 */
    private String documentName;

    /** 相似度 */
    private Double score;
}
