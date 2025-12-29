package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.vo.cart.CartItemReqVO;
import com.xhermit.xorder.domain.vo.cart.ShoppingCartRespVO;

/**
 * 购物车服务接口
 */
public interface ShoppingCartService {
    /**
     * 获取用户购物车（含购物车项）
     */
    ShoppingCartRespVO getCartByUserId(Long userId);

    /**
     * 加购菜品（已有则修改数量，无则新增）
     */
    void addCartItem(Long userId, CartItemReqVO reqVO);

    /**
     * 修改购物车项数量
     */
    void updateCartItemQuantity(Long itemId, Integer quantity);

    /**
     * 删除单个购物车项
     */
    void deleteCartItem(Long itemId);

    /**
     * 清空用户购物车
     */
    void clearCart(Long userId);
}