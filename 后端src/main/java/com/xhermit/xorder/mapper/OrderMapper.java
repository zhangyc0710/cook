package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.OrderPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单Mapper（核心：新增、查询、修改状态/支付状态）
 */
@Mapper
public interface OrderMapper {
    /**
     * 用户分页查询订单列表（PageHelper分页）
     */
    List<OrderPO> selectByUserId(@Param("userId") Long userId, 
                                @Param("orderStatus") Integer orderStatus,
                                @Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    /**
     * 根据订单ID查询（用户/商家都能用）
     */
    OrderPO selectById(@Param("orderId") Long orderId);

    /**
     * 根据订单编号查询（支付回调用）
     */
    OrderPO selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 新增订单
     */
    int insert(OrderPO orderPO);

    /**
     * 修改订单状态（接单/配送/完成/取消）
     */
    int updateOrderStatus(@Param("orderId") Long orderId, @Param("orderStatus") Integer orderStatus);

    /**
     * 修改支付状态（支付/退款）
     */
    int updatePayStatus(@Param("orderId") Long orderId, @Param("payStatus") Integer payStatus);
}