package com.xhermit.xorder.domain.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotNull;

/**
 * 订单项下单请求VO（独立类）
 */
@Data
@Schema(name = "OrderItemReqVO", description = "订单项下单请求参数")
public class OrderItemReqVO {
    //    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID", example = "1", required = true)
    private Long dishId; // 菜品ID

    //    @NotNull(message = "数量不能为空")
    @Schema(description = "数量", example = "1", required = true)
    private Integer quantity; // 数量
}