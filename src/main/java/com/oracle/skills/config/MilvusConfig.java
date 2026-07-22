package com.oracle.skills.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MilvusConfig {

    @JsonProperty
    private String uri;

    @JsonProperty
    private String database;

    @JsonProperty
    private String collection;

    @JsonProperty
    private String username;

    @JsonProperty
    private String password;

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getCollection() {
        return collection;
    }

    public void setCollection(String collection) {
        this.collection = collection;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

	@Override
	public String toString() {
		return "MilvusConfig [uri=" + uri + ", database=" + database + ", collection=" + collection + ", username="
				+ username + ", password=" + password + "]";
	}
    
    
}