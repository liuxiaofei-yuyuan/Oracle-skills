package com.oracle.skills.service;

import com.oracle.skills.embedding.EmbeddingClient;
import com.oracle.skills.llm.LlamaClient;
import com.oracle.skills.model.KnowledgeSearchResult;
import com.oracle.skills.milvus.MilvusService;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatService {

    /**
     * 默认返回前5条知识
     */
    private static final int TOP_K = 1;

    /**
     * 最大Context长度
     */
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final EmbeddingClient embeddingClient;

    private final MilvusService milvusService;

    private final LlamaClient llamaClient;

    public ChatService(EmbeddingClient embeddingClient,
                       MilvusService milvusService,
                       LlamaClient llamaClient) {

        this.embeddingClient = embeddingClient;
        this.milvusService = milvusService;
        this.llamaClient = llamaClient;

    }

    /**
     * Oracle Skills 问答入口
     */
    public String chat(String question) {

        if (question == null || question.trim().isEmpty()) {
            return "请输入问题。";
        }

        question = question.trim();

        // Step1 Embedding
        List<Float> embedding =
                embeddingClient.embedding(question);

        // Step2 向量检索
        List<KnowledgeSearchResult> knowledgeList =
                milvusService.search(
                        embedding,
                        TOP_K);

        if (knowledgeList.isEmpty()) {
            return "知识库中没有找到相关内容。";
        }

        // Step3 构建Prompt
        String prompt =
                buildPrompt(question,
                        knowledgeList);
        log.info("AI输入问题：{}", prompt);
        // Step4 调用LLM
        return llamaClient.chat(prompt);

    }
    private String buildPrompt(
            String question,
            List<KnowledgeSearchResult> knowledgeList) {

        String context =
                buildContext(knowledgeList);

        StringBuilder sb =
                new StringBuilder(8192);

        sb.append(buildSystemPrompt());

        sb.append("\n\n");

        sb.append("===== 以下是知识库内容 =====\n\n");

        sb.append(context);

        sb.append("\n\n");

        sb.append("===== 用户问题 =====\n");

        sb.append(question);

        sb.append("\n\n");

        sb.append("请严格依据知识库回答。");

        return sb.toString();

    }
   
    /**
     * 构建RAG上下文
     */
    private String buildContext(List<KnowledgeSearchResult> knowledgeList) {

        StringBuilder sb = new StringBuilder(8192);

        int index = 1;

        for (KnowledgeSearchResult item : knowledgeList) {

            sb.append("【知识片段")
              .append(index++)
              .append("】\n");

            sb.append("来源：")
              .append(item.getSource());

            if (item.getPage() != null) {

                sb.append(" (第")
                  .append(item.getPage())
                  .append("页)");

            }

            sb.append("\n");

            sb.append(item.getContent());

            sb.append("\n\n");

        }

        return sb.toString();

    }
	/**
     * System Prompt
     */
    private String buildSystemPrompt() {

        StringBuilder sb = new StringBuilder();

        sb.append("你是一名Oracle数据库专家。\n");

        sb.append("你的回答必须严格依据知识库。\n");

        sb.append("如果知识库没有相关内容，请直接回答：");

        sb.append("知识库中没有找到相关内容。\n");

        sb.append("不要编造任何Oracle命令。\n");

        sb.append("不要猜测答案。\n");

        sb.append("如果知识库中有SQL，请保留SQL原文。\n");

        sb.append("最后请注明引用来源。\n");

        return sb.toString();

    }
}
