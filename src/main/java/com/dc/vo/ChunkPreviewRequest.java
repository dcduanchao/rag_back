package com.dc.vo;

import lombok.Data;

@Data
public class ChunkPreviewRequest {
    /** 文档标题 */
    private String name;

    /** 原始文本 */
    private String content;

    /** fixed 或 paragraph */
    private String strategy;

    /** 切块大小 */
    private Integer chunkSize;

    /** 重叠字符数 */
    private Integer overlap;
}
