package com.dc.vo;

import lombok.Data;

import java.util.Map;

@Data
public class ChunkContentVO {
    /** 切片原始文本 */
    private String content;

    /** 切片序号，从0开始 */
    private Integer chunkIndex;

    /** 向量维度 */
    private Integer dimensions;

    /** Embedding 模型返回的真实向量 */
    private float[] embedding;

    /** 切片元数据 */
    private Map<String, Object> metadata;
}
