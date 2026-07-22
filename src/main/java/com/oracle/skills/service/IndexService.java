package com.oracle.skills.service;

import com.oracle.skills.embedding.EmbeddingClient;
import com.oracle.skills.milvus.MilvusService;
import com.oracle.skills.model.entity.KnowledgeChunkEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;
import java.util.UUID;

/**
 * 知识导入服务
 *
 * 支持： 1.PDF 2.Markdown 3.Text 4.Oracle Skills目录批量导入
 */
public class IndexService {

	private static final Logger log = LoggerFactory.getLogger(IndexService.class);

	/**
	 * PDF解析
	 */
	private final PdfLoaderService pdfLoader;

	/**
	 * Markdown解析
	 */
	private final MarkdownLoaderService markdownLoader;

	/**
	 * Text解析
	 */
	private final TextLoaderService textLoader;

	/**
	 * 文本切分
	 */
	private final ChunkService chunkService;

	/**
	 * Embedding
	 */
	private final EmbeddingClient embeddingClient;

	/**
	 * Milvus
	 */
	private final MilvusService milvusService;

	public IndexService(PdfLoaderService pdfLoader, MarkdownLoaderService markdownLoader, TextLoaderService textLoader,
			ChunkService chunkService, EmbeddingClient embeddingClient, MilvusService milvusService) {

		this.pdfLoader = pdfLoader;
		this.markdownLoader = markdownLoader;
		this.textLoader = textLoader;
		this.chunkService = chunkService;
		this.embeddingClient = embeddingClient;
		this.milvusService = milvusService;
	}

	/**
	 * 导入单个PDF
	 */
	public void importPdf(File pdfFile) {

		if (pdfFile == null) {
			throw new IllegalArgumentException("pdfFile不能为空");
		}

		if (!pdfFile.exists()) {
			throw new IllegalArgumentException("PDF不存在：" + pdfFile.getAbsolutePath());
		}

		String documentId = UUID.randomUUID().toString();

		importPdf(documentId, pdfFile.getName(), pdfFile);
	}

	/**
	 * 导入指定DocumentId
	 */
	public void importPdf(String documentId, String source, File pdfFile) {

		if (milvusService.exists(documentId)) {

			log.info("文档已经存在，跳过：{}", documentId);

			return;
		}

		List<PdfPage> pages = pdfLoader.load(pdfFile);

		importPages(documentId, source, pages);

		log.info("PDF导入完成：{}", source);
	}

	/**
	 * 批量导入目录 （Oracle Skills目录）
	 */
	public void importDirectory(File directory) {

		if (directory == null) {
			throw new IllegalArgumentException("目录不能为空");
		}

		if (!directory.exists()) {
			throw new IllegalArgumentException("目录不存在：" + directory.getAbsolutePath());
		}

		log.info("开始扫描目录：{}", directory.getAbsolutePath());

		scan(directory);

		log.info("目录导入完成。");
	}

	/**
	 * 递归扫描目录
	 */
	private void scan(File file) {

		if (file == null) {
			return;
		}

		if (file.isDirectory()) {

			File[] children = file.listFiles();

			if (children == null) {
				return;
			}

			for (File child : children) {
				scan(child);
			}

			return;
		}

		String fileName = file.getName().toLowerCase();

		try {

			if (fileName.endsWith(".pdf")) {

				log.info("导入PDF：{}", file.getName());

				importPdf(file);

				return;
			}

			String documentId = UUID.randomUUID().toString();

			if (fileName.endsWith(".md")) {

				log.info("导入Markdown：{}", file.getName());

				importPages(documentId, file.getName(), markdownLoader.load(file));

				return;
			}

			if (fileName.endsWith(".txt")) {

				log.info("导入Text：{}", file.getName());

				importPages(documentId, file.getName(), textLoader.load(file));

				return;
			}

			log.debug("忽略文件：{}", file.getName());

		} catch (Exception e) {

			log.error("导入失败：{}", file.getAbsolutePath(), e);

		}
	}

	/**
	 * 导入页面
	 */
	private void importPages(String documentId, String source, List<PdfPage> pages) {

		if (pages == null || pages.isEmpty()) {

			log.warn("文档为空：{}", source);

			return;
		}

		long chunkIndex = 0;

		for (PdfPage page : pages) {

			if (page == null) {
				continue;
			}

			List<String> chunks = chunkService.split(page.getContent());

			if (chunks == null || chunks.isEmpty()) {
				continue;
			}

			for (String chunk : chunks) {

				if (chunk == null || chunk.trim().isEmpty()) {

					continue;
				}

				KnowledgeChunkEntity entity = buildEntity(documentId, source, page.getPageNumber(), chunkIndex++,
						chunk);

				milvusService.insert(entity);

			}

		}

		milvusService.flush();

		log.info("导入完成：{}", source);

	}

	/**
	 * 构建KnowledgeChunkEntity
	 */
	private KnowledgeChunkEntity buildEntity(String documentId, String source, long page, long chunkIndex,
			String content) {

		KnowledgeChunkEntity entity = new KnowledgeChunkEntity();

		entity.setId(UUID.randomUUID().toString());

		entity.setDocumentId(documentId);

		entity.setKnowledgeType(detectKnowledgeType(source));

		entity.setSource(source);

		entity.setPage(page);

		entity.setChunkIndex(chunkIndex);

		entity.setContent(content);

		entity.setEmbedding(embeddingClient.embedding(content));

		return entity;

	}

	/**
	 * 根据文件名识别知识类型
	 */
	private String detectKnowledgeType(String source) {

		if (source == null) {
			return "FILE";
		}

		String name = source.toLowerCase();

		if (name.endsWith(".pdf")) {
			return "PDF";
		}

		if (name.endsWith(".md")) {
			return "MARKDOWN";
		}

		if (name.endsWith(".txt")) {
			return "TEXT";
		}

		if (name.endsWith(".html") || name.endsWith(".htm")) {
			return "HTML";
		}

		if (name.endsWith(".docx")) {
			return "WORD";
		}

		return "FILE";

	}

}