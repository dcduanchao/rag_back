package com.dc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 文档切片
 * @TableName rag_chunk
 */
@TableName(value ="rag_chunk")
@Data
public class RagChunk {
    /**
     * 切片主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 切片顺序，从0开始
     */
    private int chunkIndex;
    /**
     * 独立Qdrant UUID，不是业务主键
     */
    private String vectorId;


    /**
     * PENDING/READY/FAILED
     */
    private String indexStatus;

    /**
     * 原文页码
     */
    private Integer pageNumber;

    /**
     * 父切片ID，预留
     */
    private String parentChunkId;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;

    /**
     * 切片正文
     */
    private String content;

    /**
     * 扩展检索属性
     */
    private String metadata;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        RagChunk other = (RagChunk) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getDocumentId() == null ? other.getDocumentId() == null : this.getDocumentId().equals(other.getDocumentId()))
            && (this.getChunkIndex() == other.getChunkIndex())
            && (this.getVectorId() == null ? other.getVectorId() == null : this.getVectorId().equals(other.getVectorId()))
            && (this.getIndexStatus() == null ? other.getIndexStatus() == null : this.getIndexStatus().equals(other.getIndexStatus()))
            && (this.getPageNumber() == null ? other.getPageNumber() == null : this.getPageNumber().equals(other.getPageNumber()))
            && (this.getParentChunkId() == null ? other.getParentChunkId() == null : this.getParentChunkId().equals(other.getParentChunkId()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getDocumentId() == null) ? 0 : getDocumentId().hashCode());
        result = prime * result + getChunkIndex();
        result = prime * result + ((getVectorId() == null) ? 0 : getVectorId().hashCode());
        result = prime * result + ((getIndexStatus() == null) ? 0 : getIndexStatus().hashCode());
        result = prime * result + ((getPageNumber() == null) ? 0 : getPageNumber().hashCode());
        result = prime * result + ((getParentChunkId() == null) ? 0 : getParentChunkId().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        result = prime * result + ((getUpdatedAt() == null) ? 0 : getUpdatedAt().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", documentId=").append(documentId);
        sb.append(", chunkIndex=").append(chunkIndex);
        sb.append(", vectorId=").append(vectorId);
        sb.append(", indexStatus=").append(indexStatus);
        sb.append(", pageNumber=").append(pageNumber);
        sb.append(", parentChunkId=").append(parentChunkId);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append(", content=").append(content);
        sb.append(", metadata=").append(metadata);
        sb.append("]");
        return sb.toString();
    }
}