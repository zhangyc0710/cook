package com.xhermit.xorder.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotBlank;

/**
 * 用户登录请求VO
 */
@Data
@Schema(name = "SysUserLoginReqVO", description = "用户登录请求参数")
public class SysUserLoginReqVO {
//    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名/手机号", example = "xhermit", required = true)
    private String username; // 用户名/手机号
    @Schema(description = "密码", example = "123456", required = true)
//    @NotBlank(message = "密码不能为空")
    private String password; // 密码
}