package com.xhermit.xorder.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息返回VO（隐藏密码）
 */
@Data
@Schema(name = "SysUserRespVO", description = "用户信息返回参数（隐藏密码）")
public class SysUserRespVO {
    @Schema(description = "用户ID",example = "1",required = true)
    private Long userId;          // 用户ID
    @Schema(description = "用户名",example = "xhermit")
    private String username;      // 用户名
    @Schema(description = "角色",example = "USER")
    private String role;          // 角色
    @Schema(description = "手机号",example = "13812345678")
    private String phone;         // 手机号
    @Schema(description = "真实姓名",example = "张三")
    private String realName;      // 真实姓名
    @Schema(description = "默认地址ID",example = "1")
    private Long address;         // 默认地址ID
    @Schema(description = "状态描述",example = "正常")
    private String statusDesc;    // 状态描述（1=正常，0=禁用）
    @Schema(description = "创建时间",example = "2023-07-01 12:00:00")
    private LocalDateTime createTime; // 创建时间
    @Schema(description = "Token",example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ4aGVybWl0IiwiaWF0IjoxNjgxMjE5MzEyLCJleHAiOjE2ODExMjE5MzEyfQ.xqyZ7yZ7y")
    private String token;
}