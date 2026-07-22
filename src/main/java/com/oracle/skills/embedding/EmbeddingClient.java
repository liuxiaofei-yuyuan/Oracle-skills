package com.oracle.skills.embedding;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oracle.skills.exception.EmbeddingException;
import com.oracle.skills.http.HttpClientUtil;
import com.oracle.skills.http.HttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

/**
 * Embedding客户端
 */
public class EmbeddingClient {

	private static final Logger LOG = LoggerFactory.getLogger(EmbeddingClient.class);

	private static final String EMBEDDING_PATH = "/embedding";

	private static final String HEALTH_PATH = "/health";

	private final String embeddingUrl;

	private final HttpClientUtil httpClient;

	private final ObjectMapper mapper;

	public EmbeddingClient(String embeddingUrl) {

		this.embeddingUrl = embeddingUrl;

		this.httpClient = new HttpClientUtil();

		this.mapper = new ObjectMapper();

	}

	/**
	 * 单条Embedding
	 */
	public List<Float> embedding(String text) {

		List<List<Float>> list = embedding(Collections.singletonList(text));

		if (list.isEmpty()) {

			throw new EmbeddingException("Embedding返回为空");

		}

		return list.get(0);

	}

	/**
	 * 批量Embedding
	 */
	public List<List<Float>> embedding(List<String> texts) {

		try {

			EmbeddingRequest request = new EmbeddingRequest(texts);

			String json = mapper.writeValueAsString(request);

			String url = embeddingUrl + EMBEDDING_PATH;

			LOG.info("Calling embedding service, url={}, texts={}", url, texts.size());

			HttpResponse response = httpClient.postJson(url, json);

			LOG.info("Embedding response body={}", response.getBody());

			EmbeddingResponse embeddingResponse = mapper.readValue(response.getBody(), EmbeddingResponse.class);

			if (embeddingResponse == null) {

				throw new EmbeddingException("Embedding返回为空");

			}

			if (embeddingResponse.getEmbeddings() == null) {

				throw new EmbeddingException("Embedding向量为空");

			}

			LOG.info("Embedding success, texts={}, dimension={}", texts.size(), embeddingResponse.getDimension());

			return embeddingResponse.getEmbeddings();

		} catch (EmbeddingException e) {

			throw e;

		} catch (Exception e) {

			throw new EmbeddingException("Embedding失败", e);

		}

	}

	/**
	 * 健康检查
	 */
	public boolean health() {

		try {

			HttpResponse response = httpClient.get(embeddingUrl + HEALTH_PATH);

			LOG.info("Embedding health response={}", response.getBody());

			return response.isSuccess();

		} catch (Exception e) {

			LOG.error("Embedding health check failed", e);

			return false;

		}

	}

}