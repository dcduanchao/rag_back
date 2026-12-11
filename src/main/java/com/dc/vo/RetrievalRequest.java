package com.dc.vo;

import lombok.Data;

@Data
public class RetrievalRequest {
    /** 知识库 ID */
    private String knowledgeBaseId;

    /** 用户问题 */
    private String query;

    /** 召回数量 */
    private Integer topK;

    /** 相似度阈值 */
    private Double threshold;
}
