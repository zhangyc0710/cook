package com.xhermit.xorder.exception;

/**
 * 业务异常（Service层抛出，Controller层捕获）
 */
public class BusinessException extends RuntimeException {
    private Integer code; // 异常码（可选）

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Integer code) {
        super(message);
        this.code = code;
    }

    // getter/setter
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}