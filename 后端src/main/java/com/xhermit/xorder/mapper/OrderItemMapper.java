package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.OrderItemPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单项Mapper（核心：批量新增、根据订单ID查询）
 */
@Mapper
public interface OrderItemMapper {
    /**
     * 根据订单ID查询订单项列表
     */
    List<OrderItemPO> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 批量新增订单项（下单时）
     */
    int batchInsert(@Param("orderItems") List<OrderItemPO> orderItems);
}