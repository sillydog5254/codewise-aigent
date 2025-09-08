package io.codewise.aigent.codewise_aigent.exception;

/**
 * 文档处理异常类
 * 用于处理文档处理过程中的各种异常情况
 */
public class DocumentProcessingException extends RuntimeException {

    public DocumentProcessingException(String message) {
        super(message);
    }

    public DocumentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}