package com.oracle.skills.exception;

/**
 * Oracle Skills 项目基础异常
 */
public class SkillsException extends RuntimeException {

    /**
     * 错误码
     */
    private final String errorCode;

    public SkillsException(String message) {
        super(message);
        this.errorCode = "UNKNOWN";
    }

    public SkillsException(String errorCode,
                                 String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public SkillsException(String message,
                                 Throwable cause) {
        super(message, cause);
        this.errorCode = "UNKNOWN";
    }

    public SkillsException(String errorCode,
                                 String message,
                                 Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

}