package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.domain.po.UserAddressPO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.domain.vo.user.UserAddressReqVO;
import com.xhermit.xorder.domain.vo.user.UserAddressRespVO;
import com.xhermit.xorder.service.UserAddressService;
import com.xhermit.xorder.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址模块Controller
 */
@RestController
@RequestMapping("/user/addresses")
@Tag(name = "用户地址模块", description = "用户地址的查询、新增、修改、删除、设置默认地址接口")
public class UserAddressController {

    @Autowired
    private UserAddressService userAddressService;

    /**
     * 获取用户的所有地址
     */
    @GetMapping
    @Operation(
            summary = "获取用户的所有地址",
            description = "获取当前登录用户的所有有效地址",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = List.class))),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<List<UserAddressRespVO>> getAddresses() {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 获取用户的所有地址
        List<UserAddressRespVO> addressList = userAddressService.getAddressesByUserId(currentUser.getUserId());
        return ResultVO.success(addressList);
    }

    /**
     * 获取用户的默认地址
     */
    @GetMapping("/default")
    @Operation(
            summary = "获取用户的默认地址",
            description = "获取当前登录用户的默认地址",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = UserAddressRespVO.class))),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<UserAddressRespVO> getDefaultAddress() {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 获取用户的默认地址
        UserAddressRespVO defaultAddress = userAddressService.getDefaultAddressByUserId(currentUser.getUserId());
        return ResultVO.success(defaultAddress);
    }

    /**
     * 根据地址ID获取地址详情
     */
    @GetMapping("/{addressId}")
    @Operation(
            summary = "获取地址详情",
            description = "根据地址ID获取当前登录用户的地址详情",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = UserAddressRespVO.class))),
                    @ApiResponse(responseCode = "400", description = "地址不存在或无权限访问"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<UserAddressRespVO> getAddressDetail(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long addressId) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 获取地址详情
        UserAddressRespVO addressDetail = userAddressService.getAddressById(addressId, currentUser.getUserId());
        return ResultVO.success(addressDetail);
    }

    /**
     * 创建新地址
     */
    @PostMapping
    @Operation(
            summary = "创建新地址",
            description = "为当前登录用户创建新地址",
            responses = {
                    @ApiResponse(responseCode = "200", description = "创建成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "参数错误/地址创建失败"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<?> createAddress(
            @Parameter(description = "地址参数", required = true, schema = @Schema(implementation = UserAddressReqVO.class))
            @RequestBody UserAddressReqVO reqVO) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 创建新地址
        userAddressService.createAddress(currentUser.getUserId(), reqVO);
        return ResultVO.success();
    }

    /**
     * 更新地址
     */
    @PutMapping("/{addressId}")
    @Operation(
            summary = "更新地址",
            description = "更新当前登录用户的地址信息",
            responses = {
                    @ApiResponse(responseCode = "200", description = "更新成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "地址不存在或无权限修改/参数错误"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<?> updateAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long addressId,
            @Parameter(description = "地址参数", required = true, schema = @Schema(implementation = UserAddressReqVO.class))
            @RequestBody UserAddressReqVO reqVO) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }
        
        // 设置地址ID，确保更新的是正确的地址
        reqVO.setAddressId(addressId);

        // 更新地址
        userAddressService.updateAddress(currentUser.getUserId(), reqVO);
        return ResultVO.success();
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/{addressId}")
    @Operation(
            summary = "删除地址",
            description = "删除当前登录用户的指定地址",
            responses = {
                    @ApiResponse(responseCode = "200", description = "删除成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "地址不存在或无权限删除"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<?> deleteAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long addressId) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 删除地址
        userAddressService.deleteAddress(addressId, currentUser.getUserId());
        return ResultVO.success();
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/{addressId}/default")
    @Operation(
            summary = "设置默认地址",
            description = "将当前登录用户的指定地址设为默认地址",
            responses = {
                    @ApiResponse(responseCode = "200", description = "设置成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "地址不存在或无权限修改"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<?> setDefaultAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long addressId) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }

        // 设置默认地址
        userAddressService.setDefaultAddress(addressId, currentUser.getUserId());
        return ResultVO.success();
    }
}