package com.oracle.skills.exception;

/**
 * Embedding异常
 */
public class EmbeddingException
        extends SkillsException {

    public EmbeddingException(String message) {

        super("EMBEDDING_ERROR",
                message);

    }

    public EmbeddingException(String message,
                              Throwable cause) {

        super("EMBEDDING_ERROR",
                message,
                cause);

    }

}