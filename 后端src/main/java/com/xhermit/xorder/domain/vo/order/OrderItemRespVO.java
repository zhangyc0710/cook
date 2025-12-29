package com.xhermit.xorder.domain.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单项返回VO（订单详情展示）
 */
@Data
@Schema(name = "OrderItemRespVO", description = "订单项返回参数（订单详情展示）")
public class OrderItemRespVO {

    @Schema(description = "订单项ID",example = "1",required = true)
    private Long orderItemId;     // 订单项ID
    @Schema(description = "菜品名称",example = "鱼香肉丝")
    private String dishName;      // 菜品名称
    @Schema(description = "菜品图片",example = "http://xhermit.com/s/iii.png")
    private String imgUrl;        // 菜品图片
    @Schema(description = "菜品单价",example = "10.0")
    private BigDecimal dishPrice; // 菜品单价
    @Schema(description = "数量",example = "1")
    private Integer quantity;     // 数量
    @Schema(description = "小计",example = "10.0")
    private BigDecimal subAmount; // 小计
}