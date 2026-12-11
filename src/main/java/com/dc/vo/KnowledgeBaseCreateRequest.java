package com.dc.vo;

import lombok.Data;

@Data
public class KnowledgeBaseCreateRequest {
    /** 知识库名称 */
    private String name;

    /** 描述 */
    private String description;
}
