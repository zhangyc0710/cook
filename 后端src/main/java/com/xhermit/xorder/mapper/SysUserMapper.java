package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.SysUserPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper（核心操作：登录、注册、修改信息、禁用/启用）
 */
@Mapper
public interface SysUserMapper {
    /**
     * 根据用户名查询用户（登录用）
     */
    SysUserPO selectByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询用户
     */
    SysUserPO selectById(@Param("userId") Long userId);

    /**
     * 新增用户（注册用）
     */
    int insert(SysUserPO sysUserPO);

    /**
     * 修改用户信息（不含密码）
     */
    int update(SysUserPO sysUserPO);

    /**
     * 修改用户状态（禁用/启用）
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);
}