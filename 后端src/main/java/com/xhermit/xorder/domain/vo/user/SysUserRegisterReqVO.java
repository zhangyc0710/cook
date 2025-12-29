package com.xhermit.xorder.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotBlank;
//import javax.validation.constraints.Pattern;

/**
 * 用户注册请求VO
 */
@Data
@Schema(name = "SysUserRegisterReqVO", description = "用户注册参数")
public class SysUserRegisterReqVO {
//    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名",example = "xhermit",required = true)
    private String username; // 用户名

//    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码",example = "123456",required = true)
    private String password; // 密码

//    @NotBlank(message = "角色不能为空")
//    @Pattern(regexp = "MERCHANT|USER", message = "角色只能是MERCHANT或USER")
    @Schema(description = "角色",example = "MERCHANT",required = true)
    private String role; // 角色

//    @NotBlank(message = "手机号不能为空")
//    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    @Schema(description = "手机号",example = "13812345678",required = true)
    private String phone; // 手机号

    @Schema(description = "真实姓名",example = "小何")
    private String realName; // 真实姓名
    @Schema(description = "默认地址ID",example = "1")
    private Long address;  // 默认地址ID
}