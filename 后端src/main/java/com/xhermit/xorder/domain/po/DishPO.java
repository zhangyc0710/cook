package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品PO（对应dish表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DishPO {
    /**
     * 菜品唯一ID（对应dish_id）
     */
    private Long dishId;

    /**
     * 所属商家ID（对应merchant_id）
     */
    private Long merchantId;

    /**
     * 菜品名称（对应dish_name）
     */
    private String dishName;

    /**
     * 菜品分类（对应category）
     */
    private String category;

    /**
     * 菜品单价（元，对应price）
     */
    private BigDecimal price;

    /**
     * 库存数量（对应stock）
     */
    private Integer stock;

    /**
     * 菜品描述（对应description）
     */
    private String description;

    /**
     * 菜品图片URL（对应img_url）
     */
    private String imgUrl;

    /**
     * 状态：1上架/0下架（对应status）
     */
    private Integer status;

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