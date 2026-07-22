package com.oracle.skills.model.entity;

import java.util.List;

public class KnowledgeChunkEntity {

    /**
     * 主键
     */
    private String id;

    /**
     * 文档ID
     */
    private String documentId;

    /**
     * oracle
     */
    private String knowledgeType;

    /**
     * 来源
     */
    private String source;

    /**
     * 页码
     */
    private Long page;

    /**
     * Chunk序号
     */
    private Long chunkIndex;

    /**
     * 内容
     */
    private String content;

    /**
     * 向量
     */
    private List<Float> embedding;

    public KnowledgeChunkEntity() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getKnowledgeType() {
        return knowledgeType;
    }

    public void setKnowledgeType(String knowledgeType) {
        this.knowledgeType = knowledgeType;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Long getPage() {
        return page;
    }

    public void setPage(Long page) {
        this.page = page;
    }

    public Long getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(Long chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<Float> getEmbedding() {
        return embedding;
    }

    public void setEmbedding(List<Float> embedding) {
        this.embedding = embedding;
    }

}