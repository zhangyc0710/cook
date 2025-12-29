package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 购物车PO（对应shopping_cart表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartPO {
    /**
     * 购物车唯一ID（对应cart_id）
     */
    private Long cartId;

    /**
     * 所属用户ID（对应user_id）
     */
    private Long userId;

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