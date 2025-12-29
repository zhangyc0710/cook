package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单PO（对应order表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderPO {
    /**
     * 订单唯一ID（对应order_id）
     */
    private Long orderId;

    /**
     * 订单编号（对应order_no）
     */
    private String orderNo;

    /**
     * 下单用户ID（对应user_id）
     */
    private Long userId;

    /**
     * 订单总金额（元，对应total_amount）
     */
    private BigDecimal totalAmount;

    /**
     * 支付状态：0未支付/1已支付/2退款中/3已退款（对应pay_status）
     */
    private Integer payStatus;

    /**
     * 订单状态：0待支付/1待接单/2待配送/3已完成/4已取消（对应order_status）
     */
    private Integer orderStatus;

    /**
     * 收货姓名（对应receiver_name）
     */
    private String receiverName;

    /**
     * 收货手机号（对应receiver_phone）
     */
    private String receiverPhone;

    /**
     * 收货地址ID（对应receiver_address）
     */
    private Long receiverAddress;

    /**
     * 订单备注（对应remark）
     */
    private String remark;

    /**
     * 支付时间（对应pay_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    /**
     * 商家接单时间（对应receive_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receiveTime;

    /**
     * 配送时间（对应delivery_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    /**
     * 订单完成时间（对应finish_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;

    /**
     * 订单取消时间（对应cancel_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelTime;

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