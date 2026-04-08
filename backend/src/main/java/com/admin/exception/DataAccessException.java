package com.admin.exception;

import lombok.Getter;

/**
 * 数据访问异常
 * 用于封装底层IO异常，让上层业务能够感知系统级错误
 */
@Getter
public class DataAccessException extends RuntimeException {
    
    private final String filename;
    
    public DataAccessException(String message, String filename) {
        super(message);
        this.filename = filename;
    }
    
    public DataAccessException(String message, String filename, Throwable cause) {
        super(message, cause);
        this.filename = filename;
    }
}
