package com.oracle.skills.exception;

/**
 * HTTP请求异常
 */
public class HttpException extends SkillsException {

    /**
     * HTTP状态码
     */
    private final int httpStatus;

    public HttpException(int httpStatus,
                         String message) {

        super("HTTP_" + httpStatus, message);

        this.httpStatus = httpStatus;
    }

    public HttpException(int httpStatus,
                         String message,
                         Throwable cause) {

        super("HTTP_" + httpStatus,
                message,
                cause);

        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

}