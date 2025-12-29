package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.CartItemPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车项Mapper（核心：增删改查、清空购物车项）
 */
@Mapper
public interface CartItemMapper {
    /**
     * 根据购物车ID查询所有购物车项
     */
    List<CartItemPO> selectByCartId(@Param("cartId") Long cartId);

    /**
     * 查询购物车中是否已有该菜品（避免重复加购）
     */
    CartItemPO selectByCartIdAndDishId(@Param("cartId") Long cartId, @Param("dishId") Long dishId);

    /**
     * 根据购物车项ID查询
     */
    CartItemPO selectById(@Param("itemId") Long itemId);

    /**
     * 新增购物车项
     */
    int insert(CartItemPO cartItemPO);

    /**
     * 修改购物车项数量
     */
    int updateQuantity(@Param("itemId") Long itemId, @Param("quantity") Integer quantity);

    /**
     * 删除单个购物车项
     */
    int deleteById(@Param("itemId") Long itemId);

    /**
 * 清空购物车项（下单后）
 */
int deleteByCartId(@Param("cartId") Long cartId);

/**
 * 根据菜品ID删除所有相关的购物车项（菜品下架时）
 */
int deleteByDishId(@Param("dishId") Long dishId);
}