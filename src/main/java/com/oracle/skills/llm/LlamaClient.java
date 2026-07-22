package com.oracle.skills.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oracle.skills.exception.LlmException;
import com.oracle.skills.http.HttpClientUtil;
import com.oracle.skills.http.HttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class LlamaClient {

    private static final Logger LOG =
            LoggerFactory.getLogger(LlamaClient.class);

    /**
     * 根地址
     */
    private final String baseUrl;

    /**
     * Chat接口
     */
    private final String chatUrl;

    /**
     * 健康检查
     */
    private final String healthUrl;

    private final HttpClientUtil httpClient;

    private final ObjectMapper mapper;

    public LlamaClient(String baseUrl) {

        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0,
                    baseUrl.length() - 1);
        }

        this.baseUrl = baseUrl;

        this.chatUrl = this.baseUrl + "/v1/chat/completions";

        this.healthUrl = this.baseUrl + "/health";

        this.httpClient = new HttpClientUtil();

        this.mapper = new ObjectMapper();

    }

    /**
     * AI问答
     */
    public String chat(final String prompt) {

        try {

            Map<String, Object> request =
                    new HashMap<>();

            request.put("stream", false);

            request.put("temperature", 0.2);
            
            request.put("messages",
            	    new Object[]{
            	        new HashMap<String, Object>() {{
            	            put("role", "user");
            	            put("content", prompt);
            	        }}
            	    });


            String body =
                    mapper.writeValueAsString(request);

            HttpResponse response =
                    httpClient.postJson(
                            chatUrl,
                            body);

            JsonNode root =
                    mapper.readTree(
                            response.getBody());

            JsonNode choices =
                    root.path("choices");

            if (!choices.isArray()
                    || choices.isEmpty()) {

                throw new LlmException(
                        "LLM返回为空");

            }

            String answer =
                    choices.get(0)
                            .path("message")
                            .path("content")
                            .asText();

            LOG.info("LLM request success.");

            return answer;

        } catch (LlmException e) {

            throw e;

        } catch (Exception e) {

            throw new LlmException(
                    "LLM调用失败",
                    e);

        }

    }

    /**
     * 健康检查
     */
    public boolean health() {

        try {

            HttpResponse response =
                    httpClient.get(
                            healthUrl);

            return response.isSuccess();

        } catch (Exception e) {

            LOG.error(
                    "LLM health check failed",
                    e);

            return false;

        }

    }

}