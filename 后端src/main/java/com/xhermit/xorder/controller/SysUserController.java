package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.dto.SysUserDTO;
import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.domain.vo.user.SysUserLoginReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserLoginResultVO;
import com.xhermit.xorder.domain.vo.user.SysUserRegisterReqVO;
import com.xhermit.xorder.domain.vo.user.SysUserRespVO;
import com.xhermit.xorder.util.UserContext;
import org.springframework.beans.BeanUtils;
import com.xhermit.xorder.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户模块Controller
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户模块", description = "用户注册、登录、信息查询/修改接口")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(
            summary = "用户注册",
            description = "用户注册接口，用户名唯一，密码自动加密",
            responses = {
                    @ApiResponse(responseCode = "200", description = "注册成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户名已存在/参数错误")
            }
    )
    public ResultVO<?> register(
            @Parameter(description = "注册参数", required = true, schema = @Schema(implementation = SysUserRegisterReqVO.class))
            @RequestBody SysUserRegisterReqVO reqVO) {
        sysUserService.register(reqVO);
        return ResultVO.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(
            summary = "用户登录",
            description = "用户名+密码登录，返回用户信息（隐藏密码）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "登录成功",
                            content = @Content(schema = @Schema(implementation = SysUserLoginResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户名不存在/密码错误")
            }
    )
    public SysUserLoginResultVO login(
            @Parameter(description = "登录参数", required = true, schema = @Schema(implementation = SysUserLoginReqVO.class))
            @RequestBody SysUserLoginReqVO reqVO) {
        SysUserRespVO respVO = sysUserService.login(reqVO);
        SysUserLoginResultVO resultVO = new SysUserLoginResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(respVO);
        return resultVO;
    }
    
    /**
     * 商家登录
     */
    @PostMapping("/merchant/login")
    @Operation(
            summary = "商家登录",
            description = "商家用户名+密码登录，需验证角色为MERCHANT",
            responses = {
                    @ApiResponse(responseCode = "200", description = "登录成功",
                            content = @Content(schema = @Schema(implementation = SysUserLoginResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户名不存在/密码错误/无权限登录商家端")
            }
    )
    public SysUserLoginResultVO merchantLogin(
            @Parameter(description = "登录参数", required = true, schema = @Schema(implementation = SysUserLoginReqVO.class))
            @RequestBody SysUserLoginReqVO reqVO) {
        SysUserRespVO respVO = sysUserService.merchantLogin(reqVO);
        SysUserLoginResultVO resultVO = new SysUserLoginResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(respVO);
        return resultVO;
    }

    /**
     * 根据用户ID查询用户信息
     */
    @GetMapping("/{userId}")
    @Operation(
            summary = "查询用户信息",
            description = "根据用户ID查询用户详情",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户不存在")
            }
    )
    public ResultVO<SysUserRespVO> getUserById(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId) {
        SysUserRespVO respVO = sysUserService.getUserById(userId);
        return ResultVO.success(respVO);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    @Operation(
            summary = "获取当前登录用户信息",
            description = "从Token中获取当前登录用户信息",
            responses = {
                    @ApiResponse(responseCode = "200", description = "获取成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<SysUserRespVO> getUserInfo() {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        // 转换为响应VO
        SysUserRespVO respVO = new SysUserRespVO();
        BeanUtils.copyProperties(currentUser, respVO);
        respVO.setStatusDesc(currentUser.getStatus() == 1 ? "正常" : "禁用");
        return ResultVO.success(respVO);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    @Operation(
            summary = "更新用户信息",
            description = "更新当前登录用户的基本信息",
            responses = {
                    @ApiResponse(responseCode = "200", description = "更新成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户不存在/参数错误"),
                    @ApiResponse(responseCode = "401", description = "未登录或Token失效")
            }
    )
    public ResultVO<?> updateUserInfo(@RequestBody SysUserPO userPO) {
        // 从用户上下文中获取当前登录用户
        SysUserPO currentUser = UserContext.getUser();
        if (currentUser == null) {
            return ResultVO.error("未登录或Token失效");
        }
        // 设置要更新的用户ID为当前登录用户ID
        userPO.setUserId(currentUser.getUserId());
        // 转换为DTO
        SysUserDTO userDTO = new SysUserDTO();
        BeanUtils.copyProperties(userPO, userDTO);
        // 调用服务更新用户信息
        sysUserService.updateUser(userDTO);
        return ResultVO.success();
    }

    /**
     * 修改用户状态（禁用/启用）
     */
    @PutMapping("/status/{userId}")
    @Operation(
            summary = "修改用户状态",
            description = "0=禁用，1=启用",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "用户不存在/状态值非法")
            }
    )
    public ResultVO<?> updateUserStatus(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId,
            @Parameter(description = "状态（0=禁用，1=启用）", required = true, example = "1")
            @RequestParam Integer status) {
        sysUserService.updateUserStatus(userId, status);
        return ResultVO.success();
    }
}