package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户地址PO（对应user_address表）
 */
@Data // Lombok：生成getter/setter/toString/equals/hashCode
@NoArgsConstructor // 无参构造
@AllArgsConstructor // 全参构造
public class UserAddressPO {
    /**
     * 地址ID（对应数据库address_id）
     */
    private Long addressId;

    /**
     * 用户ID（对应数据库user_id）
     */
    private Long userId;

    /**
     * 收货人姓名（对应数据库receiver_name）
     */
    private String receiverName;

    /**
     * 收货人电话（对应数据库receiver_phone）
     */
    private String receiverPhone;

    /**
     * 省份（对应数据库province）
     */
    private String province;

    /**
     * 城市（对应数据库city）
     */
    private String city;

    /**
     * 区县（对应数据库district）
     */
    private String district;

    /**
     * 详细地址（对应数据库detail_address）
     */
    private String detailAddress;

    /**
     * 邮政编码（对应数据库postal_code）
     */
    private String postalCode;

    /**
     * 是否默认地址：0-否，1-是（对应数据库is_default）
     */
    private Integer isDefault;

    /**
     * 创建时间（对应数据库create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间（对应数据库update_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 状态：0-禁用，1-启用（对应数据库status）
     */
    private Integer status;
}