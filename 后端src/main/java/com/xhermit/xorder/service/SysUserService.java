package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.dto.SysUserDTO;
import com.xhermit.xorder.domain.vo.user.SysUserLoginReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserRegisterReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserRespVO;

/**
 * 用户服务接口
 */
public interface SysUserService {
    /**
     * 用户注册
     */
    void register(SysUserRegisterReqVO reqVO);

    /**
     * 用户登录（返回用户信息）
     */
    SysUserRespVO login(SysUserLoginReqVO reqVO);

    /**
     * 根据用户ID查询用户信息
     */
    SysUserRespVO getUserById(Long userId);

    /**
     * 修改用户信息
     */
    void updateUser(SysUserDTO userDTO);

    /**
     * 修改用户状态（禁用/启用）
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 更新用户默认地址
     */
    void updateUserDefaultAddress(Long userId, Long addressId);
    
    /**
     * 商家登录（返回用户信息，需验证角色为MERCHANT）
     */
    SysUserRespVO merchantLogin(SysUserLoginReqVO reqVO);
}