package com.xhermit.xorder.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单DTO（后端层间传输，包含订单项）
 */
@Data
public class OrderDTO {
    private Long orderId;         // 订单ID
    private String orderNo;       // 订单编号
    private Long userId;          // 用户ID
    private BigDecimal totalAmount; // 总金额
    private Integer payStatus;    // 支付状态
    private Integer orderStatus;  // 订单状态
    private String receiverName;  // 收货人
    private String receiverPhone; // 收货手机号
    private String receiverAddress; // 收货地址
    private String remark;        // 备注
    private List<OrderItemDTO> orderItems; // 订单项列表
    private LocalDateTime createTime; // 创建时间
}