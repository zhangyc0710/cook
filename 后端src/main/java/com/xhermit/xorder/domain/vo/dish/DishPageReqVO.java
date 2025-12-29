package com.xhermit.xorder.domain.vo.dish;

import com.xhermit.xorder.domain.vo.common.PageReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜品分页查询VO（继承通用分页参数）
 */
@Data
@EqualsAndHashCode(callSuper = true) // 继承PageReqVO的字段
@Schema(name = "DishPageReqVO", description = "菜品分页查询参数")
public class DishPageReqVO extends PageReqVO {
    /**
     * 商家ID（必传）
     */
    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    /**
     * 菜品分类（可选）
     */
    @Schema(description = "菜品分类", example = "甜点")
    private String category;

    /**
     * 上下架状态（可选）
     */
    @Schema(description = "上下架状态", example = "1")
    private Integer status;
}