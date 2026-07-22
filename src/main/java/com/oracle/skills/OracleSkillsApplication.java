package com.oracle.skills;

import org.glassfish.jersey.media.multipart.MultiPartFeature;

import com.oracle.skills.config.MilvusConfig;
import com.oracle.skills.embedding.EmbeddingClient;
import com.oracle.skills.llm.LlamaClient;
import com.oracle.skills.milvus.MilvusService;
import com.oracle.skills.resource.ChatResource;
import com.oracle.skills.resource.DocumentResource;
import com.oracle.skills.service.ChatService;
import com.oracle.skills.service.ChunkService;
import com.oracle.skills.service.IndexService;
import com.oracle.skills.service.MarkdownLoaderService;
import com.oracle.skills.service.PdfLoaderService;
import com.oracle.skills.service.TextLoaderService;

import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;

import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;

public class OracleSkillsApplication extends Application<OracleSkillsConfiguration> {

	public static void main(String[] args) throws Exception {

		new OracleSkillsApplication().run(args);

	}

	@Override
	public void initialize(Bootstrap<OracleSkillsConfiguration> bootstrap) {

	}

	@Override
	public void run(OracleSkillsConfiguration configuration, Environment environment) {

		/*
		 * Embedding
		 */
		EmbeddingClient embeddingClient = new EmbeddingClient(configuration.getEmbeddingUrl());

		/*
		 * LLM
		 */
		LlamaClient llamaClient = new LlamaClient(configuration.getLlmUrl());

		/*
		 * Milvus
		 */
		MilvusConfig milvus = configuration.getMilvus();

		ConnectConfig connectConfig = ConnectConfig.builder().uri(milvus.getUri()).username(milvus.getUsername())
				.password(milvus.getPassword()).dbName(milvus.getDatabase()).build();

		MilvusClientV2 milvusClient = new MilvusClientV2(connectConfig);

		/*
		 * Service
		 */

		PdfLoaderService pdfLoader = new PdfLoaderService();

		ChunkService chunkService = new ChunkService();

		MarkdownLoaderService markdownLoader = new MarkdownLoaderService();

		TextLoaderService textLoader = new TextLoaderService();

		MilvusService milvusService = new MilvusService(milvusClient, milvus);

		IndexService indexService = new IndexService(pdfLoader, markdownLoader, textLoader, chunkService,
				embeddingClient, milvusService);

		ChatService chatService = new ChatService(embeddingClient, milvusService, llamaClient);

		/*
		 * Resource
		 */
		environment.jersey().register(MultiPartFeature.class);

		environment.jersey().register(

				new DocumentResource(indexService));

		environment.jersey().register(

				new ChatResource(chatService));

		/*
		 * Startup Log
		 */

		System.out.println();

		System.out.println("==============================================");

		System.out.println(" Oracle Skills Started");

		System.out.println(" LLM        : " + configuration.getLlmUrl());

		System.out.println(" Embedding  : " + configuration.getEmbeddingUrl());

		System.out.println(" Milvus     : " + milvus.getUri());

		System.out.println(" Database   : " + milvus.getDatabase());

		System.out.println(" Collection : " + milvus.getCollection());

		System.out.println("==============================================");

		System.out.println();

	}

}