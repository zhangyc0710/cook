package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.order.OrderPageReqVO;
import com.xhermit.xorder.domain.vo.order.OrderReqVO;
import com.xhermit.xorder.domain.vo.order.OrderRespVO;

/**
 * 订单服务接口
 */
public interface OrderService {
    /**
     * 用户分页查询订单列表
     */
    PageRespVO<OrderRespVO> pageQueryOrder(OrderPageReqVO reqVO);

    /**
     * 根据订单ID查询订单详情
     */
    OrderRespVO getOrderById(Long orderId);

    /**
     * 创建订单（下单）
     */
    String createOrder(OrderReqVO reqVO);

    /**
     * 修改订单状态（接单/配送/完成/取消）
     */
    void updateOrderStatus(Long orderId, Integer orderStatus);

    /**
     * 修改支付状态（支付/退款）
     */
    void updatePayStatus(String orderNo, Integer payStatus);
}