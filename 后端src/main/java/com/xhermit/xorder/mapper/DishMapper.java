package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.DishPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品Mapper（核心操作：增删改查、上下架、修改库存）
 */
@Mapper
public interface DishMapper {
    /**
     * 商家分页查询菜品列表（PageHelper分页：Service层先调用PageHelper.startPage(pageNum, pageSize)）
     */
    List<DishPO> selectByMerchantId(@Param("merchantId") Long merchantId,
                                    @Param("category") String category,
                                    @Param("status") Integer status);

    /**
     * 根据菜品ID查询（商家/用户都能用）
     */
    DishPO selectById(@Param("dishId") Long dishId);

    /**
     * 新增菜品
     */
    int insert(DishPO dishPO);

    /**
     * 修改菜品信息（不含库存/状态）
     */
    int update(DishPO dishPO);

    /**
     * 修改菜品上下架状态
     */
    int updateStatus(@Param("dishId") Long dishId, @Param("status") Integer status);

    /**
     * 修改菜品库存（下单扣减/加购校验）
     */
    int updateStock(@Param("dishId") Long dishId, @Param("stock") Integer stock);

    /**
     * 删除菜品（物理删除，也可改逻辑删除）
     */
    int deleteById(@Param("dishId") Long dishId);
}