package com.xhermit.xorder.exception;

import com.xhermit.xorder.domain.vo.common.ResultVO;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ========== 处理业务异常（如密码错误） ==========
    @ExceptionHandler(BusinessException.class)
    public ResultVO<?> handleBusinessException(BusinessException e) {
        // 业务异常打印INFO日志（而非ERROR），避免混淆
        System.out.println("业务提示：" + e.getMessage());
        // 返回友好的错误响应（而非500系统异常）
        return ResultVO.paramFail(e.getMessage());
    }

    // ========== 处理系统异常（真正的程序故障） ==========
    @ExceptionHandler(Exception.class)
    public ResultVO<?> handleSystemException(Exception e) {
        // 系统异常才打印ERROR日志
        System.err.println("系统异常：" + e.getMessage());
        e.printStackTrace();
        return ResultVO.error("系统内部异常，请稍后重试");
    }

    // ========== 忽略favicon.ico异常 ==========
    @ExceptionHandler(NoResourceFoundException.class)
    public ResultVO<?> handleNoResourceFoundException(NoResourceFoundException e) {
        if (e.getMessage().contains("favicon.ico")) {
            return ResultVO.success();
        }
        return ResultVO.paramFail("资源不存在：" + e.getMessage());
    }
}