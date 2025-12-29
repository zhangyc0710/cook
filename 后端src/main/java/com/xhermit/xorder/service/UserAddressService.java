package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.dto.UserAddressDTO;
import com.xhermit.xorder.domain.vo.user.UserAddressReqVO;
import com.xhermit.xorder.domain.vo.user.UserAddressRespVO;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface UserAddressService {
    /**
     * 获取用户的所有地址
     */
    List<UserAddressRespVO> getAddressesByUserId(Long userId);

    /**
     * 获取用户的默认地址
     */
    UserAddressRespVO getDefaultAddressByUserId(Long userId);

    /**
     * 根据地址ID获取地址详情
     */
    UserAddressRespVO getAddressById(Long addressId, Long userId);

    /**
     * 创建新地址
     */
    void createAddress(Long userId, UserAddressReqVO reqVO);

    /**
     * 更新地址
     */
    void updateAddress(Long userId, UserAddressReqVO reqVO);

    /**
     * 删除地址
     */
    void deleteAddress(Long addressId, Long userId);

    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long addressId, Long userId);
}