package com.xhermit.xorder.domain.vo.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车项返回VO（独立类）
 */
@Data
@Schema(name = "CartItemRespVO", description = "购物车项返回参数")
public class CartItemRespVO {
    @Schema(description = "购物车项ID",example = "1",required = true)
    private Long itemId;          // 购物车项ID
    @Schema(description = "菜品ID",example = "1")
    private Long dishId;          // 菜品ID
    @Schema(description = "菜品名称",example = "鱼香肉丝")
    private String dishName;      // 菜品名称
    @Schema(description = "菜品图片",example = "https://xhermit.oss-cn-beijing.aliyuncs.com/dish/1.jpg")
    private String imgUrl;        // 菜品图片
    @Schema(description = "菜品价格",example = "10.00")
    private BigDecimal dishPrice; // 菜品单价
    @Schema(description = "数量",example = "1")
    private Integer quantity;     // 数量
    @Schema(description = "小计",example = "10.00")
    private BigDecimal subAmount; // 小计
}