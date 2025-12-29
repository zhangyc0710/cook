package com.xhermit.xorder.domain.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//import javax.validation.constraints.NotBlank;
//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.Pattern;
import java.util.List;

/**
 * 订单下单请求VO
 */
@Data
@Schema(name = "OrderReqVO", description = "订单下单请求参数")
public class OrderReqVO {
//    @NotBlank(message = "收货人姓名不能为空")
    @Schema(description = "收货人姓名", example = "张三", required = true)
    private String receiverName; // 收货人

//    @NotBlank(message = "收货手机号不能为空")
//    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    @Schema(description = "收货手机号", example = "13800000000", required = true)
    private String receiverPhone; // 收货手机号

//    @NotBlank(message = "收货地址不能为空")
    @Schema(description = "收货地址", example = "广东省深圳市南山区", required = true)
    private String receiverAddress; // 收货地址

    @Schema(description = "收货地址", example = "请填写订单备注")
    private String remark; // 备注

//    @NotNull(message = "订单项不能为空")
    @Schema(description = "订单项", required = true)
    private List<OrderItemReqVO> orderItems; // 订单项
}