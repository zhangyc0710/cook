package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单项DTO（后端层间传输）
 */
@Data
public class OrderItemDTO {
    private Long orderItemId;     // 订单项ID
    private Long orderId;         // 订单ID
    private Long dishId;          // 菜品ID
    private String dishName;      // 菜品名称（冗余）
    private BigDecimal dishPrice; // 菜品单价（冗余）
    private Integer quantity;     // 数量
    private BigDecimal subAmount; // 小计
}