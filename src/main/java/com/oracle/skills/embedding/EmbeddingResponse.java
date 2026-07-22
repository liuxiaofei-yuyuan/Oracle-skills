package com.oracle.skills.embedding;

import java.util.List;

public class EmbeddingResponse {

    private Integer dimension;

    private List<List<Float>> embeddings;

    public Integer getDimension() {
        return dimension;
    }

    public void setDimension(Integer dimension) {
        this.dimension = dimension;
    }

    public List<List<Float>> getEmbeddings() {
        return embeddings;
    }

    public void setEmbeddings(List<List<Float>> embeddings) {
        this.embeddings = embeddings;
    }

}