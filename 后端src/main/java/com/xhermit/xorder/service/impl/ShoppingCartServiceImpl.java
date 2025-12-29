package com.xhermit.xorder.service.impl;

import com.xhermit.xorder.domain.vo.cart.CartItemReqVO;
import com.xhermit.xorder.domain.vo.cart.CartItemRespVO;
import com.xhermit.xorder.domain.vo.cart.ShoppingCartRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.CartItemMapper;
import com.xhermit.xorder.mapper.DishMapper;
import com.xhermit.xorder.mapper.ShoppingCartMapper;
import com.xhermit.xorder.domain.po.CartItemPO;
import com.xhermit.xorder.domain.po.DishPO;
import com.xhermit.xorder.domain.po.ShoppingCartPO;
import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.util.UserContext;
import com.xhermit.xorder.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private CartItemMapper cartItemMapper;
    @Autowired
    private DishMapper dishMapper;

    @Override
    public ShoppingCartRespVO getCartByUserId(Long userId) {
        // 获取当前用户信息（ThreadLocal）
        SysUserPO currentUser = UserContext.getUser();
        Long currentUserId;
        
        // 如果外部传入了userId，优先使用外部传入的（用于兼容旧接口）
        if (userId != null) {
            currentUserId = userId;
        } else {
            // 否则从ThreadLocal获取
            if (currentUser == null || currentUser.getUserId() == null) {
                throw new BusinessException("用户未登录");
            }
            currentUserId = currentUser.getUserId();
        }

        // 2. 查询用户购物车（无则创建）
        ShoppingCartPO cartPO = shoppingCartMapper.selectByUserId(currentUserId);
        if (cartPO == null) {
            cartPO = new ShoppingCartPO();
            cartPO.setUserId(currentUserId);
            shoppingCartMapper.insert(cartPO);
        }

        // 3. 查询购物车项
        List<CartItemPO> cartItemPOList = cartItemMapper.selectByCartId(cartPO.getCartId());

        // 4. 组装购物车VO（使用独立的CartItemRespVO）
        ShoppingCartRespVO cartRespVO = new ShoppingCartRespVO();
        cartRespVO.setCartId(cartPO.getCartId());

        // 购物车项VO转换（直接用独立的CartItemRespVO）
        List<CartItemRespVO> itemRespVOList = cartItemPOList.stream().map(itemPO -> {
            // 查询菜品信息
            DishPO dishPO = dishMapper.selectById(itemPO.getDishId());
            if (dishPO == null) {
                throw new BusinessException("菜品不存在，购物车项ID：" + itemPO.getItemId());
            }

            CartItemRespVO itemRespVO = new CartItemRespVO();
            BeanUtils.copyProperties(itemPO, itemRespVO);
            itemRespVO.setDishName(dishPO.getDishName());
            itemRespVO.setImgUrl(dishPO.getImgUrl());
            itemRespVO.setDishPrice(dishPO.getPrice());
            // 计算小计
            BigDecimal subAmount = dishPO.getPrice().multiply(new BigDecimal(itemPO.getQuantity()));
            itemRespVO.setSubAmount(subAmount);
            return itemRespVO;
        }).collect(Collectors.toList());
        cartRespVO.setCartItems(itemRespVOList);

        // 计算总金额
        BigDecimal totalAmount = itemRespVOList.stream()
                .map(CartItemRespVO::getSubAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cartRespVO.setTotalAmount(totalAmount);

        return cartRespVO;
    }


    @Override
    @Transactional(rollbackFor = Exception.class) // 事务：加购失败回滚
    public void addCartItem(Long userId, CartItemReqVO reqVO) {
        // 1. 校验参数
        if (reqVO.getDishId() == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        if (reqVO.getQuantity() == null || reqVO.getQuantity() <= 0) {
            throw new BusinessException("数量必须大于0");
        }

        // 2. 获取当前用户信息（ThreadLocal）
        SysUserPO currentUser = UserContext.getUser();
        Long currentUserId;
        
        // 如果外部传入了userId，优先使用外部传入的（用于兼容旧接口）
        if (userId != null) {
            currentUserId = userId;
        } else {
            // 否则从ThreadLocal获取
            if (currentUser == null || currentUser.getUserId() == null) {
                throw new BusinessException("用户未登录");
            }
            currentUserId = currentUser.getUserId();
        }

        // 3. 查询菜品（校验是否上架、库存）
        DishPO dishPO = dishMapper.selectById(reqVO.getDishId());
        if (dishPO == null) {
            throw new BusinessException("菜品不存在");
        }
        if (dishPO.getStatus() != 1) {
            throw new BusinessException("菜品已下架，无法加购");
        }
        if (dishPO.getStock() < reqVO.getQuantity()) {
            throw new BusinessException("菜品库存不足，当前库存：" + dishPO.getStock());
        }

        // 4. 获取用户购物车
        ShoppingCartPO cartPO = shoppingCartMapper.selectByUserId(currentUserId);
        if (cartPO == null) {
            cartPO = new ShoppingCartPO();
            cartPO.setUserId(currentUserId);
            shoppingCartMapper.insert(cartPO);
        }

        // 5. 检查购物车中是否已有该菜品
        CartItemPO existItemPO = cartItemMapper.selectByCartIdAndDishId(cartPO.getCartId(), reqVO.getDishId());
        if (existItemPO != null) {
            // 已有则修改数量
            int newQuantity = existItemPO.getQuantity() + reqVO.getQuantity();
            // 校验库存
            if (dishPO.getStock() < newQuantity) {
                throw new BusinessException("菜品库存不足，当前库存：" + dishPO.getStock());
            }
            cartItemMapper.updateQuantity(existItemPO.getItemId(), newQuantity);
        } else {
            // 无则新增购物车项
            CartItemPO cartItemPO = new CartItemPO();
            cartItemPO.setCartId(cartPO.getCartId());
            cartItemPO.setDishId(reqVO.getDishId());
            cartItemPO.setQuantity(reqVO.getQuantity());
            cartItemMapper.insert(cartItemPO);
        }
    }

    @Override
    public void updateCartItemQuantity(Long itemId, Integer quantity) {
        // 1. 校验参数
        if (itemId == null) {
            throw new BusinessException("购物车项ID不能为空");
        }
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("数量必须大于0");
        }

        // 2. 获取当前用户信息（ThreadLocal）
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null || currentUser.getUserId() == null) {
            throw new BusinessException("用户未登录");
        }
        Long userId = currentUser.getUserId();

        // 3. 校验购物车项是否存在且属于当前用户
        CartItemPO existItemPO = cartItemMapper.selectById(itemId);
        if (existItemPO == null) {
            throw new BusinessException("购物车项不存在");
        }
        // 通过userId获取购物车，验证购物车项归属
        ShoppingCartPO cartPO = shoppingCartMapper.selectByUserId(userId);
        if (cartPO == null || !cartPO.getCartId().equals(existItemPO.getCartId())) {
            throw new BusinessException("无权修改该购物车项");
        }

        // 4. 校验菜品库存
        DishPO dishPO = dishMapper.selectById(existItemPO.getDishId());
        if (dishPO == null) {
            throw new BusinessException("菜品不存在");
        }
        if (dishPO.getStock() < quantity) {
            throw new BusinessException("菜品库存不足，当前库存：" + dishPO.getStock());
        }

        // 5. 修改数量
        cartItemMapper.updateQuantity(itemId, quantity);
    }

    @Override
    public void deleteCartItem(Long itemId) {
        // 1. 校验参数
        if (itemId == null) {
            throw new BusinessException("购物车项ID不能为空");
        }

        // 2. 获取当前用户信息（ThreadLocal）
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null || currentUser.getUserId() == null) {
            throw new BusinessException("用户未登录");
        }
        Long userId = currentUser.getUserId();

        // 3. 校验购物车项是否存在且属于当前用户
        CartItemPO existItemPO = cartItemMapper.selectById(itemId);
        if (existItemPO == null) {
            throw new BusinessException("购物车项不存在");
        }
        // 通过userId获取购物车，验证购物车项归属
        ShoppingCartPO cartPO = shoppingCartMapper.selectByUserId(userId);
        if (cartPO == null || !cartPO.getCartId().equals(existItemPO.getCartId())) {
            throw new BusinessException("无权删除该购物车项");
        }

        // 4. 删除
        cartItemMapper.deleteById(itemId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        // 1. 获取当前用户信息（ThreadLocal）
        SysUserPO currentUser = UserContext.getUser();
        Long currentUserId;
        
        // 如果外部传入了userId，优先使用外部传入的（用于兼容旧接口）
        if (userId != null) {
            currentUserId = userId;
        } else {
            // 否则从ThreadLocal获取
            if (currentUser == null || currentUser.getUserId() == null) {
                throw new BusinessException("用户未登录");
            }
            currentUserId = currentUser.getUserId();
        }

        // 2. 查询购物车
        ShoppingCartPO cartPO = shoppingCartMapper.selectByUserId(currentUserId);
        if (cartPO == null) {
            return; // 无购物车，无需清空
        }

        // 3. 清空购物车项
        cartItemMapper.deleteByCartId(cartPO.getCartId());
    }
}