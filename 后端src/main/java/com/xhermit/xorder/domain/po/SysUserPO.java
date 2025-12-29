package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户DO（对应sys_user表）
 */
@Data // Lombok：生成getter/setter/toString/equals/hashCode
@NoArgsConstructor // 无参构造
@AllArgsConstructor // 全参构造
public class SysUserPO {
    /**
     * 用户唯一ID（对应数据库user_id）
     */
    private Long userId;

    /**
     * 登录用户名（对应username）
     */
    private String username;

    /**
     * 密码（BCrypt加密，对应password）
     */
    private String password;

    /**
     * 角色：MERCHANT（商家）/USER（普通用户）（对应role）
     */
    private String role;

    /**
     * 手机号（对应phone）
     */
    private String phone;

    /**
     * 真实姓名（对应real_name）
     */
    private String realName;

    /**
     * 默认地址ID（外键，关联user_address表的address_id）
     */
    private Long address;

    /**
     * 状态：1正常/0禁用（对应status）
     */
    private Integer status;

    /**
     * 创建时间（对应create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间（对应update_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}