package com.xhermit.xorder.domain.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单返回VO（前端展示）
 */
@Data
@Schema(name = "OrderRespVO", description = "订单返回参数（订单详情展示）")
public class OrderRespVO {
    @Schema(description = "订单ID", example = "1", required = true)
    private Long orderId;         // 订单ID
    @Schema(description = "订单编号", example = "20231010123456789", required = true)
    private String orderNo;       // 订单编号
    @Schema(description = "用户ID", example = "1", required = true)
    private BigDecimal totalAmount; // 总金额
    @Schema(description = "支付状态", example = "1", required = true)
    private String payStatusDesc; // 支付状态描述
    @Schema(description = "订单状态", example = "1", required = true)
    private String orderStatusDesc; // 订单状态描述
    @Schema(description = "收货人", example = "张三", required = true)
    private String receiverName;  // 收货人\
    @Schema(description = "收货手机号", example = "138****1234", required = true)
    private String receiverPhone; // 收货手机号（脱敏：138****1234）
    @Schema(description = "收货地址", example = "广东省深圳市南山区", required = true)
    private String receiverAddress; // 收货地址
    @Schema(description = "备注", example = "请尽快发货")
    private String remark;        // 备注
    @Schema(description = "订单项", required = true)
    private List<OrderItemRespVO> orderItems; // 订单项
    @Schema(description = "创建时间", example = "2023-10-10 10:10:10", required = true)
    private LocalDateTime createTime; // 创建时间
}