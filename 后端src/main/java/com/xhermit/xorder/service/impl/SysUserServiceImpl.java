package com.xhermit.xorder.service.impl;

import com.xhermit.xorder.domain.dto.SysUserDTO;
import com.xhermit.xorder.domain.vo.user.SysUserLoginReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserRegisterReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.SysUserMapper;
import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.service.SysUserService;
import com.xhermit.xorder.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


/**
 * 用户服务实现
 */
@Service
public class SysUserServiceImpl implements SysUserService {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JwtUtil jwtUtil;
    // 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(SysUserRegisterReqVO reqVO) {
        // 1. 校验用户名是否已存在
        SysUserPO existUser = sysUserMapper.selectByUsername(reqVO.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 转换VO到PO，密码加密
        SysUserPO userPO = new SysUserPO();
        BeanUtils.copyProperties(reqVO, userPO);
        userPO.setPassword(passwordEncoder.encode(reqVO.getPassword())); // 密码加密
        userPO.setStatus(1); // 默认启用
        userPO.setRole("USER"); // 默认设置为普通用户角色

        // 3. 插入数据库
        sysUserMapper.insert(userPO);
    }

    @Override
    public SysUserRespVO login(SysUserLoginReqVO reqVO) {
        // 1. 校验参数
        if (!StringUtils.hasText(reqVO.getUsername()) || !StringUtils.hasText(reqVO.getPassword())) {
            throw new BusinessException("用户名或密码不能为空");
        }

        // 2. 查询用户
        SysUserPO userPO = sysUserMapper.selectByUsername(reqVO.getUsername());
        if (userPO == null) {
            throw new BusinessException("用户名不存在");
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(reqVO.getPassword(), userPO.getPassword())) {
            throw new BusinessException("密码错误");
        }
        // 4. 生成JWT
        String token = jwtUtil.generateToken(reqVO.getUsername());

        // 5. 转换PO到VO
        SysUserRespVO respVO = new SysUserRespVO();
        BeanUtils.copyProperties(userPO, respVO);
        respVO.setStatusDesc(userPO.getStatus() == 1 ? "正常" : "禁用");
        respVO.setToken(token);
        return respVO;
    }

    @Override
    public SysUserRespVO getUserById(Long userId) {
        // 1. 查询用户
        SysUserPO userPO = sysUserMapper.selectById(userId);
        if (userPO == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 转换PO到VO
        SysUserRespVO respVO = new SysUserRespVO();
        BeanUtils.copyProperties(userPO, respVO);
        respVO.setStatusDesc(userPO.getStatus() == 1 ? "正常" : "禁用");
        return respVO;
    }

    @Override
    public void updateUser(SysUserDTO userDTO) {
        // 1. 校验用户是否存在
        SysUserPO existUser = sysUserMapper.selectById(userDTO.getUserId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. DTO 转换为 PO（核心修复：属性拷贝）
        SysUserPO userPO = new SysUserPO();
        // 拷贝DTO的属性到PO（仅拷贝名称和类型一致的属性）
        BeanUtils.copyProperties(userDTO, userPO);

        // 3. 调用Mapper的update方法，传入PO对象
        sysUserMapper.update(userPO);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        // 1. 校验状态
        if (status != 0 && status != 1) {
            throw new BusinessException("状态只能是0（禁用）或1（启用）");
        }

        // 2. 校验用户是否存在
        SysUserPO existUser = sysUserMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 更新状态
        sysUserMapper.updateStatus(userId, status);
    }

    @Override
    public void updateUserDefaultAddress(Long userId, Long addressId) {
        // 1. 校验用户是否存在
        SysUserPO existUser = sysUserMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 更新用户默认地址
        SysUserPO userPO = new SysUserPO();
        userPO.setUserId(userId);
        userPO.setAddress(addressId);
        sysUserMapper.update(userPO);
    }

    @Override
    public SysUserRespVO merchantLogin(SysUserLoginReqVO reqVO) {
        // 1. 校验参数
        if (!StringUtils.hasText(reqVO.getUsername()) || !StringUtils.hasText(reqVO.getPassword())) {
            throw new BusinessException("用户名或密码不能为空");
        }

        // 2. 查询用户
        SysUserPO userPO = sysUserMapper.selectByUsername(reqVO.getUsername());
        if (userPO == null) {
            throw new BusinessException("用户名不存在");
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(reqVO.getPassword(), userPO.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 4. 校验角色是否为MERCHANT
        if (!"MERCHANT".equals(userPO.getRole())) {
            throw new BusinessException("无权限登录商家端");
        }

        // 5. 生成JWT
        String token = jwtUtil.generateToken(reqVO.getUsername());

        // 6. 转换PO到VO
        SysUserRespVO respVO = new SysUserRespVO();
        BeanUtils.copyProperties(userPO, respVO);
        respVO.setStatusDesc(userPO.getStatus() == 1 ? "正常" : "禁用");
        respVO.setToken(token);
        return respVO;
    }
}