package com.oracle.skills.exception;

/**
 * 大模型调用异常
 */
public class LlmException
        extends SkillsException {

    public LlmException(String message) {

        super("LLM_ERROR",
                message);

    }

    public LlmException(String message,
                        Throwable cause) {

        super("LLM_ERROR",
                message,
                cause);

    }

}