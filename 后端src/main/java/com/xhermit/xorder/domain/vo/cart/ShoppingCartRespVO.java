package com.xhermit.xorder.domain.vo.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;
import java.math.BigDecimal;

/**
 * 购物车返回VO
 */
@Data
@Schema(name = "ShoppingCartRespVO", description = "购物车返回参数")
public class ShoppingCartRespVO {
    @Schema(description = "购物车ID", example = "1", required = true)
    private Long cartId; // 购物车ID
    // 引用独立的CartItemRespVO
    @Schema(description = "购物车项列表",example = "[]")
    private List<CartItemRespVO> cartItems;
    @Schema(description = "购物车总金额", example = "100.00", required = true)
    private BigDecimal totalAmount; // 购物车总金额
}