package com.dc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文档索引状态枚举
 */
@Getter
@AllArgsConstructor
public enum DocumentStatusEnum {

    /** 草稿，等待构建索引 */
    DRAFT("DRAFT", "待构建索引"),

    /** 正在向量化并写入Qdrant */
    INDEXING("INDEXING", "正在构建索引"),

    /** 索引构建完成，可以参与检索 */
    READY("READY", "索引就绪"),

    /** 索引构建失败，允许重新构建 */
    FAILED("FAILED", "索引失败"),

    /** 正在删除文档及关联向量 */
    DELETING("DELETING", "正在删除");

    /** 状态编码 */
    private final String code;

    /** 状态描述 */
    private final String description;
}