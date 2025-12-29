package com.xhermit.xorder.domain.vo.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.Positive;

/**
 * 购物车项操作请求VO（加购/修改数量/删除）
 */
@Data
@Schema(name = "CartItemReqVO", description = "购物车项操作请求参数")
public class CartItemReqVO {
//    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID", example = "1", required = true)
    private Long dishId; // 菜品ID

//    @NotNull(message = "数量不能为空")
//    @Positive(message = "数量必须大于0")
    @Schema(description = "数量（删除时传1即可）", example = "1", required = true)
    private Integer quantity; // 数量（删除时传1即可，业务层处理）
}