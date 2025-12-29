package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 购物车项PO（对应cart_item表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemPO {
    /**
     * 购物车项唯一ID（对应item_id）
     */
    private Long itemId;

    /**
     * 所属购物车ID（对应cart_id）
     */
    private Long cartId;

    /**
     * 菜品ID（对应dish_id）
     */
    private Long dishId;

    /**
     * 菜品数量（对应quantity）
     */
    private Integer quantity;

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