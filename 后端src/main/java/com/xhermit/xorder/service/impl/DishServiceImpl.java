package com.xhermit.xorder.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.xhermit.xorder.domain.dto.DishDTO;
import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.dish.DishPageReqVO;
import com.xhermit.xorder.domain.vo.dish.DishReqVO;
import com.xhermit.xorder.domain.vo.dish.DishRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.DishMapper;
import com.xhermit.xorder.mapper.CartItemMapper;
import com.xhermit.xorder.domain.po.DishPO;
import com.xhermit.xorder.service.DishService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品服务实现
 */
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    
    @Autowired
    private CartItemMapper cartItemMapper;

    @Override
    public PageRespVO<DishRespVO> pageQueryDish(DishPageReqVO reqVO) {
        // 1. 校验参数
        // 商家ID为1
        reqVO.setMerchantId(1L);
        // 分页参数合理化
        int pageNum = reqVO.getPageNum() < 1 ? 1 : reqVO.getPageNum();
        int pageSize = reqVO.getPageSize() > 100 ? 100 : reqVO.getPageSize();

        // 2. 开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<DishPO> dishPOList = dishMapper.selectByMerchantId(
                reqVO.getMerchantId(),  // 可能为null，表示查询所有商家
                reqVO.getCategory(),
                reqVO.getStatus()
        );
        Page<DishPO> dishPage = (Page<DishPO>) dishPOList;

        // 3. PO转换为VO
        List<DishRespVO> respVOList = dishPOList.stream().map(po -> {
            DishRespVO respVO = new DishRespVO();
            BeanUtils.copyProperties(po, respVO);
            return respVO;
        }).collect(Collectors.toList());

        // 4. 封装分页结果
        return PageRespVO.build(pageNum, pageSize, dishPage.getTotal(), respVOList);
    }

    @Override
    public DishRespVO getDishById(Long dishId) {
        // 1. 查询菜品
        DishPO dishPO = dishMapper.selectById(dishId);
        if (dishPO == null) {
            throw new BusinessException("菜品不存在");
        }

        // 2. 转换PO到VO
        DishRespVO respVO = new DishRespVO();
        BeanUtils.copyProperties(dishPO, respVO);
        return respVO;
    }

    @Override
    public void addDish(DishReqVO reqVO) {
        // 1. 校验参数
        if (reqVO.getMerchantId() == null) {
            throw new BusinessException("商家ID不能为空");
        }
        if (!StringUtils.hasText(reqVO.getDishName())) {
            throw new BusinessException("菜品名称不能为空");
        }
        if (reqVO.getPrice() == null || reqVO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("菜品单价必须大于0");
        }
        if (reqVO.getStock() == null || reqVO.getStock() < 0) {
            throw new BusinessException("库存不能为负数");
        }

        // 2. 转换VO到PO
        DishPO dishPO = new DishPO();
        BeanUtils.copyProperties(reqVO, dishPO);

        // 3. 新增菜品
        dishMapper.insert(dishPO);
    }

    @Override
    public void updateDish(DishReqVO reqVO) {
        // 1. 校验参数
        if (reqVO.getDishId() == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        if (reqVO.getMerchantId() == null) {
            throw new BusinessException("商家ID不能为空");
        }

        // 2. 校验菜品是否存在且属于当前商家
        DishPO existPO = dishMapper.selectById(reqVO.getDishId());
        if (existPO == null) {
            throw new BusinessException("菜品不存在");
        }
        if (!existPO.getMerchantId().equals(reqVO.getMerchantId())) {
            throw new BusinessException("无权修改其他商家的菜品");
        }

        // 3. 转换VO到PO
        DishPO dishPO = new DishPO();
        BeanUtils.copyProperties(reqVO, dishPO);

        // 4. 修改菜品
        dishMapper.update(dishPO);
    }

    @Override
    public void updateDishStatus(Long dishId, Integer status) {
        // 1. 校验参数
        if (dishId == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        if (status != 0 && status != 1) {
            throw new BusinessException("状态只能是0（下架）或1（上架）");
        }

        // 2. 校验菜品是否存在
        DishPO existPO = dishMapper.selectById(dishId);
        if (existPO == null) {
            throw new BusinessException("菜品不存在");
        }

        // 3. 修改状态
        dishMapper.updateStatus(dishId, status);
    }

    @Override
    public void updateDishStock(Long dishId, Integer stock) {
        // 1. 校验参数
        if (dishId == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        if (stock < 0) {
            throw new BusinessException("库存不能为负数");
        }

        // 2. 校验菜品是否存在
        DishPO existPO = dishMapper.selectById(dishId);
        if (existPO == null) {
            throw new BusinessException("菜品不存在");
        }

        // 3. 修改库存
        dishMapper.updateStock(dishId, stock);
    }

    @Override
    public void deleteDish(Long dishId) {
        // 1. 校验菜品是否存在
        DishPO existPO = dishMapper.selectById(dishId);
        if (existPO == null) {
            throw new BusinessException("菜品不存在");
        }

        // 2. 删除所有包含该菜品的购物车项
        cartItemMapper.deleteByDishId(dishId);

        // 3. 删除菜品
        dishMapper.deleteById(dishId);
    }
}