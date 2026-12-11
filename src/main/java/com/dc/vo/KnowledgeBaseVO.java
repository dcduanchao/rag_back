package com.dc.vo;

import lombok.Data;

@Data
public class KnowledgeBaseVO {
    /** 知识库自增 ID 的十进制字符串 */
    private String id;

    /** 知识库名称 */
    private String name;

    /** 描述 */
    private String description;
}
