package com.xhermit.xorder.domain.vo.dish;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotBlank;
//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 菜品新增/修改请求VO
 */
@Data
@Schema(name = "DishReqVO", description = "菜品新增/修改请求参数")
public class DishReqVO {
    @Schema(description = "菜品ID（修改时传，新增不传）", example = "1")
    private Long dishId; // 菜品ID（修改时传，新增不传）

//    @NotNull(message = "商家ID不能为空")
    @Schema(description = "商家ID", example = "1", required = true)
    private Long merchantId; // 商家ID

//    @NotBlank(message = "菜品名称不能为空")
    @Schema(description = "菜品名称", example = "鱼香肉丝", required = true)
    private String dishName; // 菜品名称

    @Schema(description = "菜品分类", example = "菜品")
    private String category; // 菜品分类

//    @NotNull(message = "菜品单价不能为空")
//    @Positive(message = "单价必须大于0")
    @Schema(description = "菜品单价", example = "10.00", required = true)
    private BigDecimal price; // 单价

//    @NotNull(message = "库存不能为空")
    @Schema(description = "库存", example = "10", required = true)
    private Integer stock; // 库存

    @Schema(description = "描述", example = "清蒸鱼香肉丝")
    private String description; // 描述

    @Schema(description = "图片URL", example = "https://example.com/fish.jpg")
    private String imgUrl;      // 图片URL

//    @NotNull(message = "上下架状态不能为空")

    @Schema(description = "上下架状态，1上架/0下架", example = "1", required = true)
    private Integer status; // 1上架/0下架
}