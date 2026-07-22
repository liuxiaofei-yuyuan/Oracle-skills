package com.oracle.skills.milvus;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.oracle.skills.config.MilvusConfig;
import com.oracle.skills.model.entity.KnowledgeChunkEntity;
import com.oracle.skills.model.KnowledgeSearchResult;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.service.utility.request.FlushReq;
import io.milvus.v2.service.vector.request.DeleteReq;
import io.milvus.v2.service.vector.request.InsertReq;
import io.milvus.v2.service.vector.request.QueryReq;
import io.milvus.v2.service.vector.request.SearchReq;
import io.milvus.v2.service.vector.request.data.FloatVec;
import io.milvus.v2.service.vector.response.DeleteResp;
import io.milvus.v2.service.vector.response.InsertResp;
import io.milvus.v2.service.vector.response.QueryResp;
import io.milvus.v2.service.vector.response.SearchResp;
import io.milvus.v2.service.vector.request.data.BaseVector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

public class MilvusService {

    private final MilvusClientV2 client;
    private final MilvusConfig config;
    private final Gson gson = new Gson();

    public MilvusService(MilvusClientV2 client,
                         MilvusConfig config) {
        this.client = client;
        this.config = config;
    }

    /**
     * 单条插入
     */
    public InsertResp insert(KnowledgeChunkEntity entity) {
        return insert(Collections.singletonList(entity));
    }

    /**
     * 批量插入
     */
    public InsertResp insert(List<KnowledgeChunkEntity> entities) {

        List<JsonObject> rows = new ArrayList<JsonObject>();

        for (KnowledgeChunkEntity e : entities) {
            rows.add(toJson(e));
        }

        InsertReq request = InsertReq.builder()
                .collectionName(config.getCollection())
                .data(rows)
                .build();

        return client.insert(request);
    }

    /**
     * 向量检索
     */
    public List<KnowledgeSearchResult> search(List<Float> vector, int topK) {

        Map<String, Object> searchParams = new HashMap<String, Object>();
        searchParams.put("metric_type", "L2");
        searchParams.put("ef", 128);
        
        List<BaseVector> vectors = new ArrayList<BaseVector>();
        vectors.add(new FloatVec(vector));

        SearchReq request = SearchReq.builder()
                .collectionName(config.getCollection())
                .annsField("embedding")
                .topK(topK)
                .data(vectors)
                .searchParams(searchParams)
                .outputFields(toOutputFields())
                .build();

        SearchResp resp = client.search(request);

        List<KnowledgeSearchResult> resultList = new ArrayList<KnowledgeSearchResult>();

        for (List<SearchResp.SearchResult> list : resp.getSearchResults()) {

            for (SearchResp.SearchResult r : list) {

                KnowledgeSearchResult item = new KnowledgeSearchResult();

                item.setId(String.valueOf(r.getId()));
                item.setScore(r.getScore());

                Map<String, Object> entity = r.getEntity();

                item.setDocumentId(String.valueOf(entity.get("documentId")));
                item.setKnowledgeType(String.valueOf(entity.get("knowledgeType")));
                item.setSource(String.valueOf(entity.get("source")));
                item.setContent(String.valueOf(entity.get("content")));

                if (entity.get("page") != null) {
                    item.setPage(Long.parseLong(entity.get("page").toString()));
                }

                if (entity.get("chunkIndex") != null) {
                    item.setChunkIndex(Long.parseLong(entity.get("chunkIndex").toString()));
                }

                resultList.add(item);
            }
        }
        
        //return resultList.sort((a, b)->Float.compare(b.getScore(),a.getScore()));
        return resultList;
    }

    /**
     * 删除 document
     */
    public long deleteByDocumentId(String documentId) {

        DeleteReq req = DeleteReq.builder()
                .collectionName(config.getCollection())
                .filter("documentId == \"" + documentId + "\"")
                .build();

        DeleteResp resp = client.delete(req);

        return resp.getDeleteCnt();
    }

    /**
     * JSON转换
     */
    private JsonObject toJson(KnowledgeChunkEntity e) {

        JsonObject obj = new JsonObject();

        obj.addProperty("id", e.getId());
        obj.addProperty("documentId", e.getDocumentId());
        obj.addProperty("knowledgeType", e.getKnowledgeType());
        obj.addProperty("source", e.getSource());
        obj.addProperty("page", e.getPage());
        obj.addProperty("chunkIndex", e.getChunkIndex());
        obj.addProperty("content", e.getContent());

        obj.add("embedding", gson.toJsonTree(e.getEmbedding()));

        return obj;
    }

    /**
     * 输出字段
     */
    private List<String> toOutputFields() {

        List<String> fields = new ArrayList<String>();

        fields.add("id");
        fields.add("documentId");
        fields.add("knowledgeType");
        fields.add("source");
        fields.add("page");
        fields.add("chunkIndex");
        fields.add("content");

        return fields;
    }

    public boolean exists(String documentId) {

        List<Map<String, Object>> list =
                query(
                        "documentId == \"" +
                                documentId +
                                "\"");

        return !list.isEmpty();

    }

    /**
     * Flush
     */
    public void flush() {
  
        client.flush(

                FlushReq.builder()

                        .collectionNames(
                                Collections.singletonList(
                                        config.getCollection()))

                        .waitFlushedTimeoutMs(
                                30000L)

                        .build()

        );

    }
    
    /**
     * 查询Document
     */
    public List<Map<String, Object>> query(
            String filter) {

        QueryReq request =

                QueryReq.builder()

                        .collectionName(
                                config.getCollection())

                        .filter(filter)

                        .outputFields(
                                Collections.singletonList("*"))

                        .build();

        QueryResp resp =
                client.query(request);

        List<Map<String, Object>> list =
                new ArrayList<>();

        for (QueryResp.QueryResult r :
                resp.getQueryResults()) {

            list.add(r.getEntity());

        }

        return list;

    }
}