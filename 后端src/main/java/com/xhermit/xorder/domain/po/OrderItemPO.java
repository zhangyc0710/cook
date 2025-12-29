package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单项PO（对应order_item表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemPO {
    /**
     * 订单项唯一ID（对应order_item_id）
     */
    private Long orderItemId;

    /**
     * 所属订单ID（对应order_id）
     */
    private Long orderId;

    /**
     * 菜品ID（对应dish_id）
     */
    private Long dishId;

    /**
     * 下单时的菜品名称（冗余，对应dish_name）
     */
    private String dishName;

    /**
     * 下单时的菜品单价（冗余，对应dish_price）
     */
    private BigDecimal dishPrice;

    /**
     * 菜品数量（对应quantity）
     */
    private Integer quantity;

    /**
     * 订单项小计（对应sub_amount）
     */
    private BigDecimal subAmount;

    /**
     * 创建时间（对应create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}