package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车DTO（后端层间传输，包含购物车项）
 */
@Data
public class ShoppingCartDTO {
    private Long cartId;          // 购物车ID
    private Long userId;          // 用户ID
    private List<CartItemDTO> cartItems; // 购物车项列表
    private LocalDateTime updateTime; // 更新时间
}