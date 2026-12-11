package com.dc.vo;

import lombok.Data;

@Data
public class DocumentVO {
    /** 文档 ID */
    private String id;

    /** 知识库 ID */
    private String knowledgeBaseId;

    /** 文档名称 */
    private String name;

    /** DRAFT / INDEXING / READY / FAILED / DELETING */
    private String status;
}
