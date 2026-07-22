package com.oracle.skills.http;

import com.oracle.skills.exception.HttpException;
import okhttp3.ConnectionPool;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 全局HTTP客户端
 *
 * Oracle Skills所有HTTP请求统一入口
 */
public class HttpClientUtil {

    private static final Logger LOG =
            LoggerFactory.getLogger(HttpClientUtil.class);

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    /**
     * 默认UserAgent
     */
    private static final String USER_AGENT =
            "OracleSkills/1.0";

    /**
     * 全局OkHttpClient
     */
    private final OkHttpClient client;

    public HttpClientUtil() {

        this.client =
                new OkHttpClient.Builder()

                        //连接超时
                        .connectTimeout(30, TimeUnit.SECONDS)

                        //读取超时
                        .readTimeout(300, TimeUnit.SECONDS)

                        //写超时
                        .writeTimeout(300, TimeUnit.SECONDS)

                        //连接池
                        .connectionPool(
                                new ConnectionPool(
                                        20,
                                        5,
                                        TimeUnit.MINUTES))

                        //失败自动重连
                        .retryOnConnectionFailure(true)

                        .build();

    }

    /**
     * GET
     */
    public HttpResponse get(String url) {

        return get(url, null);

    }

    /**
     * GET(Header)
     */
    public HttpResponse get(
            String url,
            Map<String, String> headers) {

        Request.Builder builder =
                new Request.Builder()

                        .url(url)

                        .get()

                        .header(
                                "User-Agent",
                                USER_AGENT);

        addHeaders(builder, headers);

        return execute(builder.build());

    }

    /**
     * POST(JSON)
     */
    public HttpResponse postJson(
            String url,
            String json) {

        return postJson(
                url,
                json,
                null);

    }

    /**
     * POST(JSON+Header)
     */
    public HttpResponse postJson(
            String url,
            String json,
            Map<String, String> headers) {

        RequestBody body =
                RequestBody.create(
                        json,
                        JSON);

        Request.Builder builder =
                new Request.Builder()

                        .url(url)

                        .post(body)

                        .header(
                                "User-Agent",
                                USER_AGENT);

        addHeaders(builder, headers);

        return execute(builder.build());

    }

    /**
     * 增加Header
     */
    private void addHeaders(Request.Builder builder, Map<String, String> headers) {
        if (headers == null || headers.isEmpty()) {
            return;
        }
        
        Headers.Builder headersBuilder = new Headers.Builder();
        
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            headersBuilder.add(entry.getKey(), entry.getValue());
        }
        
        builder.headers(headersBuilder.build());
    }

    /**
     * 执行HTTP请求
     */
    private HttpResponse execute(
            Request request) {

        long begin =
                System.currentTimeMillis();

        LOG.info(
                "{} {}",
                request.method(),
                request.url());

        try (Response response =
                     client.newCall(request).execute()) {

            String body = "";

            if (response.body() != null) {

                body =
                        response.body().string();

            }

            long cost =
                    System.currentTimeMillis()
                            - begin;

            LOG.info(
                    "{} {} {} {}ms",
                    request.method(),
                    request.url(),
                    response.code(),
                    cost);

            LOG.debug(body);

            HttpResponse httpResponse =
                    new HttpResponse(

                            response.code(),

                            response.isSuccessful(),

                            body);

            if (!httpResponse.isSuccess()) {

                throw new HttpException(

                        httpResponse.getCode(),

                        body);

            }

            return httpResponse;

        } catch (HttpException e) {

            throw e;

        } catch (Exception e) {

            LOG.error(
                    "HTTP调用失败",
                    e);

            throw new HttpException(

                    500,

                    e.getMessage(),

                    e);

        }

    }

}