package com.xhermit.xorder.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户地址请求VO（用于地址创建/更新请求）
 */
@Data
@Schema(description = "用户地址请求参数")
public class UserAddressReqVO {
    /**
     * 地址ID（更新时必填）
     */
    @Schema(description = "地址ID，更新时必填", example = "1")
    private Long addressId;

    /**
     * 收货人姓名
     */
    @Schema(description = "收货人姓名", required = true, example = "张三")
    private String receiverName;

    /**
     * 收货人电话
     */
    @Schema(description = "收货人电话", required = true, example = "13800138000")
    private String receiverPhone;

    /**
     * 省份
     */
    @Schema(description = "省份", required = true, example = "广东省")
    private String province;

    /**
     * 城市
     */
    @Schema(description = "城市", required = true, example = "深圳市")
    private String city;

    /**
     * 区县
     */
    @Schema(description = "区县", required = true, example = "南山区")
    private String district;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址", required = true, example = "科技园南区T2栋")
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
}