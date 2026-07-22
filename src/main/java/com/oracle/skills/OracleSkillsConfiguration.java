package com.oracle.skills;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oracle.skills.config.MilvusConfig;

import io.dropwizard.core.Configuration;
import jakarta.validation.constraints.NotEmpty;


public class OracleSkillsConfiguration extends Configuration {

    @NotEmpty
    @JsonProperty
    private String llmUrl;

    @NotEmpty
    @JsonProperty
    private String embeddingUrl;

    @JsonProperty("milvus")
    private MilvusConfig milvus;


    
    public MilvusConfig getMilvus() {
        return milvus;
    }

    public void setMilvus(MilvusConfig milvus) {
        this.milvus = milvus;
    }

	public String getLlmUrl() {
		return llmUrl;
	}

	public void setLlmUrl(String llmUrl) {
		this.llmUrl = llmUrl;
	}

	public String getEmbeddingUrl() {
		return embeddingUrl;
	}

	public void setEmbeddingUrl(String embeddingUrl) {
		this.embeddingUrl = embeddingUrl;
	}


    
}