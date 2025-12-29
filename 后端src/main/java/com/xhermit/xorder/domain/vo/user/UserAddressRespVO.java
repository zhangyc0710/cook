package com.xhermit.xorder.domain.vo.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户地址响应VO（用于地址查询响应）
 */
@Data
@Schema(description = "用户地址响应数据")
public class UserAddressRespVO {
    /**
     * 地址ID
     */
    @Schema(description = "地址ID", example = "1")
    private Long addressId;

    /**
     * 收货人姓名
     */
    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    /**
     * 收货人电话
     */
    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    /**
     * 省份
     */
    @Schema(description = "省份", example = "广东省")
    private String province;

    /**
     * 城市
     */
    @Schema(description = "城市", example = "深圳市")
    private String city;

    /**
     * 区县
     */
    @Schema(description = "区县", example = "南山区")
    private String district;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址", example = "科技园南区T2栋")
    private String detailAddress;

    /**
     * 邮政编码
     */
    @Schema(description = "邮政编码", example = "518057")
    private String postalCode;

    /**
     * 是否默认地址：0-否，1-是
     */
    @Schema(description = "是否默认地址：0-否，1-是", example = "1")
    private Integer isDefault;

    /**
     * 状态：0-禁用，1-启用
     */
    @Schema(description = "状态：0-禁用，1-启用", example = "1")
    private Integer status;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 完整地址（省份+城市+区县+详细地址）
     */
    @Schema(description = "完整地址")
    private String fullAddress;

    // 计算完整地址
    public String getFullAddress() {
        return province + city + district + detailAddress;
    }
}