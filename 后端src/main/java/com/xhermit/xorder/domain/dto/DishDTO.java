package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品DTO（后端层间传输）
 */
@Data
public class DishDTO {
    private Long dishId;          // 菜品ID
    private Long merchantId;      // 商家ID
    private String dishName;      // 菜品名称
    private String category;      // 菜品分类
    private BigDecimal price;     // 单价
    private Integer stock;        // 库存
    private String description;   // 描述
    private String imgUrl;        // 图片URL
    private Integer status;       // 状态：1上架/0下架
    private LocalDateTime createTime; // 创建时间
}