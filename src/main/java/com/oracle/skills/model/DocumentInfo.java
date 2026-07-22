package com.oracle.skills.model;

import java.io.File;

public class DocumentInfo {

    /**
     * 文档唯一ID
     */
    private String documentId;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件
     */
    private File file;

    /**
     * 文件大小
     */
    private long fileSize;

    /**
     * 最后修改时间
     */
    private long lastModified;

    /**
     * 知识分类
     */
    private String knowledgeType;

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public long getLastModified() {
        return lastModified;
    }

    public void setLastModified(long lastModified) {
        this.lastModified = lastModified;
    }

    public String getKnowledgeType() {
        return knowledgeType;
    }

    public void setKnowledgeType(String knowledgeType) {
        this.knowledgeType = knowledgeType;
    }

}