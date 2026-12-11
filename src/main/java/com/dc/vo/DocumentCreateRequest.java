package com.dc.vo;

import lombok.Data;
import java.util.List;

@Data
public class DocumentCreateRequest {
    /**
     * 知识库 ID
     */
    private String knowledgeBaseId;

    /**
     * 文档标题
     */
    private String name;

    /**
     * 原始文本
     */
    private String content;

    /**
     * 切块策略
     */
    private String strategy;

    /**
     * 切块大小
     */
    private Integer chunkSize;

    /**
     * 重叠字符数
     */
    private Integer overlap;
}


