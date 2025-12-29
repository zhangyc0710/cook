package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.UserAddressPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户地址Mapper（核心操作：查询、新增、修改、删除、设置默认地址）
 */
@Mapper
public interface UserAddressMapper {
    /**
     * 根据用户ID查询所有地址
     */
    List<UserAddressPO> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据地址ID和用户ID查询地址
     */
    UserAddressPO selectById(@Param("addressId") Long addressId, @Param("userId") Long userId);

    /**
     * 根据用户ID查询默认地址
     */
    UserAddressPO selectDefaultByUserId(@Param("userId") Long userId);

    /**
     * 新增地址
     */
    int insert(UserAddressPO userAddressPO);

    /**
     * 更新地址
     */
    int update(UserAddressPO userAddressPO);

    /**
     * 删除地址
     */
    int delete(@Param("addressId") Long addressId, @Param("userId") Long userId);

    /**
     * 将用户的所有地址设置为非默认
     */
    int updateAllNonDefault(@Param("userId") Long userId);

    /**
     * 设置默认地址
     */
    int updateDefault(@Param("addressId") Long addressId, @Param("userId") Long userId);
}