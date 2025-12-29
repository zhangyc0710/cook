package com.xhermit.xorder.service.impl;

import com.xhermit.xorder.domain.dto.UserAddressDTO;
import com.xhermit.xorder.domain.po.UserAddressPO;
import com.xhermit.xorder.domain.vo.user.UserAddressReqVO;
import com.xhermit.xorder.domain.vo.user.UserAddressRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.UserAddressMapper;
import com.xhermit.xorder.service.SysUserService;
import com.xhermit.xorder.service.UserAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户地址服务实现类
 */
@Service
public class UserAddressServiceImpl implements UserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private SysUserService sysUserService;

    @Override
    public List<UserAddressRespVO> getAddressesByUserId(Long userId) {
        // 查询用户的所有地址
        List<UserAddressPO> addressPOList = userAddressMapper.selectByUserId(userId);
        // 转换为响应VO
        List<UserAddressRespVO> addressRespVOList = new ArrayList<>();
        for (UserAddressPO addressPO : addressPOList) {
            UserAddressRespVO addressRespVO = new UserAddressRespVO();
            BeanUtils.copyProperties(addressPO, addressRespVO);
            addressRespVOList.add(addressRespVO);
        }
        return addressRespVOList;
    }

    @Override
    public UserAddressRespVO getDefaultAddressByUserId(Long userId) {
        // 查询用户的默认地址
        UserAddressPO addressPO = userAddressMapper.selectDefaultByUserId(userId);
        if (addressPO == null) {
            return null;
        }
        // 转换为响应VO
        UserAddressRespVO addressRespVO = new UserAddressRespVO();
        BeanUtils.copyProperties(addressPO, addressRespVO);
        return addressRespVO;
    }

    @Override
    public UserAddressRespVO getAddressById(Long addressId, Long userId) {
        // 查询地址详情
        UserAddressPO addressPO = userAddressMapper.selectById(addressId, userId);
        if (addressPO == null) {
            throw new BusinessException("地址不存在或无权限访问");
        }
        // 转换为响应VO
        UserAddressRespVO addressRespVO = new UserAddressRespVO();
        BeanUtils.copyProperties(addressPO, addressRespVO);
        return addressRespVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAddress(Long userId, UserAddressReqVO reqVO) {
        // 创建PO对象
        UserAddressPO addressPO = new UserAddressPO();
        BeanUtils.copyProperties(reqVO, addressPO);
        addressPO.setUserId(userId);
        addressPO.setStatus(1);

        // 如果是默认地址，先将该用户的所有地址设置为非默认
        if (reqVO.getIsDefault() != null && reqVO.getIsDefault() == 1) {
            userAddressMapper.updateAllNonDefault(userId);
        } else {
            // 如果不是默认地址，检查是否已有默认地址
            UserAddressPO defaultAddress = userAddressMapper.selectDefaultByUserId(userId);
            if (defaultAddress == null) {
                // 如果没有默认地址，将当前地址设为默认
                addressPO.setIsDefault(1);
            } else {
                addressPO.setIsDefault(0);
            }
        }

        // 插入地址
        int result = userAddressMapper.insert(addressPO);
        if (result != 1) {
            throw new BusinessException("地址创建失败");
        }

        // 如果是默认地址，更新用户表中的默认地址ID
        if (addressPO.getIsDefault() == 1) {
            sysUserService.updateUserDefaultAddress(userId, addressPO.getAddressId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, UserAddressReqVO reqVO) {
        // 验证地址是否存在且属于当前用户
        UserAddressPO existingAddress = userAddressMapper.selectById(reqVO.getAddressId(), userId);
        if (existingAddress == null || !existingAddress.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在或无权限修改");
        }

        // 创建PO对象
        UserAddressPO addressPO = new UserAddressPO();
        BeanUtils.copyProperties(reqVO, addressPO);
        addressPO.setUserId(userId);

        // 如果是默认地址，先将该用户的所有地址设置为非默认
        if (reqVO.getIsDefault() != null && reqVO.getIsDefault() == 1) {
            userAddressMapper.updateAllNonDefault(userId);
        }

        // 更新地址
        int result = userAddressMapper.update(addressPO);
        if (result != 1) {
            throw new BusinessException("地址更新失败");
        }

        // 如果是默认地址，更新用户表中的默认地址ID
        if (reqVO.getIsDefault() != null && reqVO.getIsDefault() == 1) {
            sysUserService.updateUserDefaultAddress(userId, reqVO.getAddressId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long addressId, Long userId) {
        // 验证地址是否存在且属于当前用户
        UserAddressPO existingAddress = userAddressMapper.selectById(addressId, userId);
        if (existingAddress == null || !existingAddress.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在或无权限删除");
        }

        // 删除地址
        int result = userAddressMapper.delete(addressId, userId);
        if (result != 1) {
            throw new BusinessException("地址删除失败");
        }

        // 如果删除的是默认地址，将最新的地址设为默认
        if (existingAddress.getIsDefault() == 1) {
            List<UserAddressPO> addressPOList = userAddressMapper.selectByUserId(userId);
            if (!addressPOList.isEmpty()) {
                UserAddressPO firstAddress = addressPOList.get(0);
                userAddressMapper.updateDefault(firstAddress.getAddressId(), userId);
                // 更新用户表中的默认地址ID为新的默认地址
                sysUserService.updateUserDefaultAddress(userId, firstAddress.getAddressId());
            } else {
                // 如果没有剩余地址，将用户表中的默认地址设为null
                sysUserService.updateUserDefaultAddress(userId, null);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long addressId, Long userId) {
        // 验证地址是否存在且属于当前用户
        UserAddressPO existingAddress = userAddressMapper.selectById(addressId, userId);
        if (existingAddress == null || !existingAddress.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在或无权限修改");
        }

        // 先将该用户的所有地址设置为非默认
        userAddressMapper.updateAllNonDefault(userId);

        // 再将指定地址设置为默认
        int result = userAddressMapper.updateDefault(addressId, userId);
        if (result != 1) {
            throw new BusinessException("设置默认地址失败");
        }

        // 更新用户表中的默认地址
        sysUserService.updateUserDefaultAddress(userId, addressId);
    }
}