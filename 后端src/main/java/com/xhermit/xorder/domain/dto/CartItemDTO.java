package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项DTO（后端层间传输）
 */
@Data
public class CartItemDTO {
    private Long itemId;          // 购物车项ID
    private Long cartId;          // 购物车ID
    private Long dishId;          // 菜品ID
    private String dishName;      // 菜品名称（冗余）
    private BigDecimal dishPrice; // 菜品单价（冗余）
    private Integer quantity;     // 数量
}