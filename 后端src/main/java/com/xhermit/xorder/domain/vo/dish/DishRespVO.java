package com.xhermit.xorder.domain.vo.dish;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品返回VO（前端展示）
 */
@Data
@Schema(name = "DishRespVO", description = "菜品返回参数")
public class DishRespVO {
    @Schema(description = "菜品ID",example = "1",required = true)
    private Long dishId;          // 菜品ID
    @Schema(description = "菜品名称",example = "牛排")
    private String dishName;      // 菜品名称
    @Schema(description = "菜品分类",example = "主食")
    private String category;      // 菜品分类
    @Schema(description = "菜品单价",example = "10.00")
    private BigDecimal price;     // 单价
    @Schema(description = "库存",example = "巴西牛排")
    private String description;   // 描述
    @Schema(description = "图片URL",example = "https://example.com/dish.jpg")
    private String imgUrl;        // 图片URL
    @Schema(description = "状态",example = "1")
    private Integer status;    // 状态描述（上架/下架）
    @Schema(description = "创建时间",example = "2023-05-01 12:00:00")
    private LocalDateTime createTime; // 创建时间
}