package com.oracle.skills.http;

/**
 * HTTP响应对象
 */
public class HttpResponse {

    /**
     * HTTP状态码
     */
    private final int code;

    /**
     * 是否成功
     */
    private final boolean success;

    /**
     * 响应Body
     */
    private final String body;

    public HttpResponse(int code,
                        boolean success,
                        String body) {

        this.code = code;
        this.success = success;
        this.body = body;
    }

    public int getCode() {
        return code;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String toString() {

        return "HttpResponse{" +
                "code=" + code +
                ", success=" + success +
                ", body='" + body + '\'' +
                '}';
    }

}