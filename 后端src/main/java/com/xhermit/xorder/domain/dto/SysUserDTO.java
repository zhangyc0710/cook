package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户DTO（后端层间传输）
 */
@Data
public class SysUserDTO {
    private Long userId;          // 用户ID
    private String username;      // 用户名
    private String role;          // 角色：MERCHANT/USER
    private String phone;         // 手机号
    private String realName;      // 真实姓名
    private Long address;         // 默认地址ID
    private Integer status;       // 状态：1正常/0禁用
    private LocalDateTime createTime; // 创建时间
}