package com.xhermit.xorder.domain.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一响应结果VO
 * @param <T> 响应数据类型
 */
@Data
@Schema(name = "ResultVO", description = "所有接口的统一返回格式", type = "object")
public class ResultVO<T> {
    /**
     * 响应码：200成功，400参数错误，500系统异常
     */
    @Schema(description = "响应码", example = "200")
    private Integer code;

    /**
     * 响应消息
     */
    @Schema(description = "响应消息", example = "操作成功")
    private String message;

    /**
     * 响应数据
     */
    @Schema(description = "响应数据", type = "object")
    private T data;

    // ========== 静态构造方法（简化调用） ==========
    /**
     * 成功响应（带数据）
     */
    public static <T> ResultVO<T> success(T data) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ResultVO<T> success() {
        return success(null);
    }

    /**
     * 失败响应
     */
    public static <T> ResultVO<T> fail(Integer code, String message) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    /**
     * 参数错误失败响应
     */
    public static <T> ResultVO<T> paramFail(String message) {
        return fail(400, message);
    }

    /**
     * 系统异常失败响应
     */
    public static <T> ResultVO<T> error(String message) {
        return fail(500, message);
    }
}