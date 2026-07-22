package com.oracle.skills.embedding;

import java.util.List;

public class EmbeddingRequest {

    private List<String> texts;

    public EmbeddingRequest() {
    }

    public EmbeddingRequest(List<String> texts) {
        this.texts = texts;
    }

    public List<String> getTexts() {
        return texts;
    }

    public void setTexts(List<String> texts) {
        this.texts = texts;
    }

}