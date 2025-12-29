package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.ShoppingCartPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 购物车Mapper（核心：查询用户购物车、新增购物车）
 */
@Mapper
public interface ShoppingCartMapper {
    /**
     * 根据用户ID查询购物车（一个用户一个购物车）
     */
    ShoppingCartPO selectByUserId(@Param("userId") Long userId);

    /**
     * 新增购物车（用户首次加购时创建）
     */
    int insert(ShoppingCartPO shoppingCartPO);

    /**
     * 删除用户购物车（下单后清空/用户手动清空）
     */
    int deleteByUserId(@Param("userId") Long userId);
}