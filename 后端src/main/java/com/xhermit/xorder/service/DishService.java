package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.dto.DishDTO;
import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.dish.DishPageReqVO;
import com.xhermit.xorder.domain.vo.dish.DishReqVO;
import com.xhermit.xorder.domain.vo.dish.DishRespVO;

/**
 * 菜品服务接口
 */
public interface DishService {
    /**
     * 商家分页查询菜品列表
     */
    PageRespVO<DishRespVO> pageQueryDish(DishPageReqVO reqVO);

    /**
     * 根据菜品ID查询菜品
     */
    DishRespVO getDishById(Long dishId);

    /**
     * 新增菜品
     */
    void addDish(DishReqVO reqVO);

    /**
     * 修改菜品信息
     */
    void updateDish(DishReqVO reqVO);

    /**
     * 修改菜品上下架状态
     */
    void updateDishStatus(Long dishId, Integer status);

    /**
     * 修改菜品库存
     */
    void updateDishStock(Long dishId, Integer stock);

    /**
     * 删除菜品
     */
    void deleteDish(Long dishId);
}