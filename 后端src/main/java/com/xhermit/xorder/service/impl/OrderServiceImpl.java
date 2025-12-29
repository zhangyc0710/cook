package com.xhermit.xorder.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.xhermit.xorder.domain.vo.order.*;
import com.xhermit.xorder.util.UserContext;
import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.domain.po.ShoppingCartPO;
import com.xhermit.xorder.domain.po.CartItemPO;
import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.DishMapper;
import com.xhermit.xorder.mapper.OrderItemMapper;
import com.xhermit.xorder.mapper.OrderMapper;
import com.xhermit.xorder.mapper.SysUserMapper;
import com.xhermit.xorder.mapper.ShoppingCartMapper;
import com.xhermit.xorder.mapper.CartItemMapper;
import com.xhermit.xorder.domain.po.DishPO;
import com.xhermit.xorder.domain.po.OrderItemPO;
import com.xhermit.xorder.domain.po.OrderPO;
import com.xhermit.xorder.service.OrderService;
import com.xhermit.xorder.service.UserAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private UserAddressService userAddressService;

    // 生成订单编号（时间戳+随机数）
    private String generateOrderNo() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = String.valueOf(new Random().nextInt(900000) + 100000); // 6位随机数
        return timeStr + randomStr;
    }

    @Override
    public PageRespVO<OrderRespVO> pageQueryOrder(OrderPageReqVO reqVO) {
        // 1. 从上下文获取当前用户信息
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }
        Long currentUserId = currentUser.getUserId();
        
        // 2. 分页参数合理化
        int pageNum = reqVO.getPageNum() < 1 ? 1 : reqVO.getPageNum();
        int pageSize = reqVO.getPageSize() > 100 ? 100 : reqVO.getPageSize();

        // 3. 分页查询订单
        PageHelper.startPage(pageNum, pageSize);
        List<OrderPO> orderPOList = orderMapper.selectByUserId(currentUserId, reqVO.getOrderStatus(), reqVO.getStartDate(), reqVO.getEndDate());
        Page<OrderPO> orderPage = (Page<OrderPO>) orderPOList;

        // 3. PO转换为VO
        List<OrderRespVO> respVOList = orderPOList.stream().map(po -> {
            OrderRespVO respVO = new OrderRespVO();
            BeanUtils.copyProperties(po, respVO);

            // 状态描述
            respVO.setPayStatusDesc(po.getPayStatus() == 1 ? "已支付" : "未支付");
            respVO.setOrderStatusDesc(getOrderStatusDesc(po.getOrderStatus()));
            // 手机号脱敏
            respVO.setReceiverPhone(desensitizePhone(po.getReceiverPhone()));
            
            // 根据地址ID查询完整地址信息
            if (po.getReceiverAddress() != null) {
                try {
                    com.xhermit.xorder.domain.vo.user.UserAddressRespVO addressRespVO = userAddressService.getAddressById(po.getReceiverAddress(), po.getUserId());
                    if (addressRespVO != null) {
                        // 组装完整地址字符串
                        String fullAddress = addressRespVO.getProvince() + addressRespVO.getCity() + addressRespVO.getDistrict() + addressRespVO.getDetailAddress();
                        respVO.setReceiverAddress(fullAddress);
                    }
                } catch (BusinessException e) {
                    // 地址不存在或无权限访问时，设置默认提示信息
                    respVO.setReceiverAddress("地址信息不可用");
                }
            }

            // 订单项
            List<OrderItemPO> orderItemPOList = orderItemMapper.selectByOrderId(po.getOrderId());
            List<OrderItemRespVO> itemRespVOList = orderItemPOList.stream().map(itemPO -> {
                OrderItemRespVO itemRespVO = new OrderItemRespVO();
                BeanUtils.copyProperties(itemPO, itemRespVO);
                // 补充菜品图片（可选）
                DishPO dishPO = dishMapper.selectById(itemPO.getDishId());
                if (dishPO != null) {
                    itemRespVO.setImgUrl(dishPO.getImgUrl());
                }
                return itemRespVO;
            }).collect(Collectors.toList());
            respVO.setOrderItems(itemRespVOList);

            return respVO;
        }).collect(Collectors.toList());

        // 4. 封装分页结果
        return PageRespVO.build(pageNum, pageSize, orderPage.getTotal(), respVOList);
    }

    @Override
    public OrderRespVO getOrderById(Long orderId) {
        // 1. 查询订单
        OrderPO orderPO = orderMapper.selectById(orderId);
        if (orderPO == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 转换为VO
        OrderRespVO respVO = new OrderRespVO();
        BeanUtils.copyProperties(orderPO, respVO);
        respVO.setPayStatusDesc(orderPO.getPayStatus() == 1 ? "已支付" : "未支付");
        respVO.setOrderStatusDesc(getOrderStatusDesc(orderPO.getOrderStatus()));
        respVO.setReceiverPhone(desensitizePhone(orderPO.getReceiverPhone()));
        
        // 3. 根据地址ID查询完整地址信息
        if (orderPO.getReceiverAddress() != null) {
            try {
                com.xhermit.xorder.domain.vo.user.UserAddressRespVO addressRespVO = userAddressService.getAddressById(orderPO.getReceiverAddress(), orderPO.getUserId());
                if (addressRespVO != null) {
                    // 组装完整地址字符串
                    String fullAddress = addressRespVO.getProvince() + addressRespVO.getCity() + addressRespVO.getDistrict() + addressRespVO.getDetailAddress();
                    respVO.setReceiverAddress(fullAddress);
                }
            } catch (BusinessException e) {
                // 地址不存在或无权限访问时，设置默认提示信息
                respVO.setReceiverAddress("地址信息不可用");
            }
        }

        // 4. 订单项
        List<OrderItemPO> orderItemPOList = orderItemMapper.selectByOrderId(orderId);
        List<OrderItemRespVO> itemRespVOList = orderItemPOList.stream().map(itemPO -> {
            OrderItemRespVO itemRespVO = new OrderItemRespVO();
            BeanUtils.copyProperties(itemPO, itemRespVO);
            DishPO dishPO = dishMapper.selectById(itemPO.getDishId());
            if (dishPO != null) {
                itemRespVO.setImgUrl(dishPO.getImgUrl());
            }
            return itemRespVO;
        }).collect(Collectors.toList());
        respVO.setOrderItems(itemRespVOList);

        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 事务：下单失败回滚（库存、订单、订单项）
    public String createOrder(OrderReqVO reqVO) {
        // 1. 从上下文获取当前用户信息
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }
        // 从上下文获取当前用户ID
        Long currentUserId = currentUser.getUserId();
        
        // 2. 验证当前用户是否有默认地址
        if (currentUser.getAddress() == null) {
            throw new BusinessException("用户地址不能为空，请先完善个人信息");
        }
        
        // 3. 验证前端传入的订单项
        List<OrderItemReqVO> orderItems = reqVO.getOrderItems();
        if (orderItems == null || orderItems.isEmpty()) {
            throw new BusinessException("订单项不能为空，无法创建订单");
        }
        
        // 4. 构建订单项PO + 扣减库存（仅处理订单项，不计算总金额）
        List<OrderItemPO> orderItemPOList = orderItems.stream().map(item -> {
            // 校验菜品
            DishPO dishPO = dishMapper.selectById(item.getDishId());
            if (dishPO == null) {
                throw new BusinessException("菜品不存在：ID=" + item.getDishId());
            }
            if (dishPO.getStatus() != 1) {
                throw new BusinessException("菜品已下架：" + dishPO.getDishName());
            }
            // 校验库存
            if (dishPO.getStock() < item.getQuantity()) {
                throw new BusinessException("菜品库存不足：" + dishPO.getDishName() + "，当前库存：" + dishPO.getStock());
            }

            // 扣减库存
            dishMapper.updateStock(dishPO.getDishId(), dishPO.getStock() - item.getQuantity());

            // 组装订单项PO
            OrderItemPO orderItemPO = new OrderItemPO();
            orderItemPO.setDishId(dishPO.getDishId());
            orderItemPO.setDishName(dishPO.getDishName());
            orderItemPO.setDishPrice(dishPO.getPrice());
            orderItemPO.setQuantity(item.getQuantity());
            BigDecimal subAmount = dishPO.getPrice().multiply(new BigDecimal(item.getQuantity()));
            orderItemPO.setSubAmount(subAmount);

            return orderItemPO;
        }).collect(Collectors.toList());

        // 5. 计算总金额
        BigDecimal totalAmount = orderItemPOList.stream()
                .map(OrderItemPO::getSubAmount) // 取每个订单项的小计
                .reduce(BigDecimal.ZERO, BigDecimal::add); // 累加得到总金额

        // 6. 根据地址ID查询完整地址信息
        Long addressId = currentUser.getAddress();
        com.xhermit.xorder.domain.vo.user.UserAddressRespVO addressRespVO = userAddressService.getAddressById(addressId, currentUserId);
        if (addressRespVO == null) {
            throw new BusinessException("用户地址不存在，请先完善个人信息");
        }
        
        // 验证地址信息完整性
        if (!StringUtils.hasText(addressRespVO.getReceiverName())) {
            throw new BusinessException("收货人姓名不能为空，请先完善地址信息");
        }
        if (!StringUtils.hasText(addressRespVO.getReceiverPhone()) || addressRespVO.getReceiverPhone().length() != 11) {
            throw new BusinessException("收货人手机号格式错误，请先完善地址信息");
        }
        if (!StringUtils.hasText(addressRespVO.getProvince()) || !StringUtils.hasText(addressRespVO.getCity()) || 
            !StringUtils.hasText(addressRespVO.getDistrict()) || !StringUtils.hasText(addressRespVO.getDetailAddress())) {
            throw new BusinessException("地址信息不完整，请先完善地址信息");
        }
        
        // 7. 生成订单PO
        OrderPO orderPO = new OrderPO();
        String orderNo = generateOrderNo();
        orderPO.setOrderNo(orderNo);
        orderPO.setUserId(currentUserId);
        orderPO.setTotalAmount(totalAmount);
        orderPO.setPayStatus(0); // 0-未支付
        orderPO.setOrderStatus(0); // 0-待支付
        // 从地址信息中自动填充收货信息
        orderPO.setReceiverName(addressRespVO.getReceiverName());
        orderPO.setReceiverPhone(addressRespVO.getReceiverPhone());
        // 设置收货地址ID
        orderPO.setReceiverAddress(addressId);
        orderPO.setRemark(reqVO.getRemark());

        // 8. 新增订单
        orderMapper.insert(orderPO);

        // 9. 批量新增订单项（设置订单ID）
        orderItemPOList.forEach(itemPO -> itemPO.setOrderId(orderPO.getOrderId()));
        orderItemMapper.batchInsert(orderItemPOList);

        // 10. 返回订单编号
        return orderNo;
    }

    @Override
    public void updateOrderStatus(Long orderId, Integer orderStatus) {
        // 1. 校验参数
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        if (!List.of(0, 1, 2, 3, 4).contains(orderStatus)) {
            throw new BusinessException("订单状态不合法：0-待支付，1-待接单，2-配送中，3-已完成，4-已取消");
        }

        // 2. 校验订单是否存在
        OrderPO existPO = orderMapper.selectById(orderId);
        if (existPO == null) {
            throw new BusinessException("订单不存在");
        }

        // 3. 修改订单状态
        orderMapper.updateOrderStatus(orderId, orderStatus);
    }

    @Override
    public void updatePayStatus(String orderNo, Integer payStatus) {
        // 1. 校验参数
        if (!StringUtils.hasText(orderNo)) {
            throw new BusinessException("订单编号不能为空");
        }
        if (payStatus != 0 && payStatus != 1) {
            throw new BusinessException("支付状态只能是0（未支付）或1（已支付）");
        }

        // 2. 校验订单是否存在
        OrderPO existPO = orderMapper.selectByOrderNo(orderNo);
        if (existPO == null) {
            throw new BusinessException("订单不存在");
        }

        // 3. 修改支付状态
        orderMapper.updatePayStatus(existPO.getOrderId(), payStatus);
        // 支付成功后，更新订单状态为“待接单”
        if (payStatus == 1) {
            orderMapper.updateOrderStatus(existPO.getOrderId(), 1);
        }
    }

    // 订单状态描述转换
    private String getOrderStatusDesc(Integer status) {
        switch (status) {
            case 0: return "待支付";
            case 1: return "待接单";
            case 2: return "配送中";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知状态";
        }
    }

    // 手机号脱敏
    private String desensitizePhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}