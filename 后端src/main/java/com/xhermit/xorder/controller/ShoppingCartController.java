package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.vo.cart.CartItemReqVO;
import com.xhermit.xorder.domain.vo.cart.ShoppingCartResultVO;
import com.xhermit.xorder.domain.vo.cart.ShoppingCartRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.service.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车模块Controller
 */
@RestController
@RequestMapping("/cart")
@Tag(name = "购物车模块", description = "购物车查询、加购、修改数量、删除接口")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    /**
     * 查询用户购物车
     */
    @GetMapping
    @Operation(
            summary = "查询购物车",
            description = "查询当前登录用户的购物车（含购物车项、总金额）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = ShoppingCartResultVO.class))),
                    @ApiResponse(responseCode = "401", description = "用户未登录")
            }
    )
    public ShoppingCartResultVO getCartByUserId() {
        ShoppingCartRespVO respVO = shoppingCartService.getCartByUserId(null);
        ShoppingCartResultVO resultVO = new ShoppingCartResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(respVO);
        return resultVO;
    }

    /**
     * 加购菜品
     */
    @PostMapping("/add")
    @Operation(
            summary = "加购菜品",
            description = "当前登录用户加购菜品，已有则累加数量，无则新增（校验库存）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "加购成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在/库存不足"),
                    @ApiResponse(responseCode = "401", description = "用户未登录")
            }
    )
    public ResultVO<?> addCartItem(
            @Parameter(description = "加购参数", required = true, schema = @Schema(implementation = CartItemReqVO.class))
            @RequestBody CartItemReqVO reqVO) {
        shoppingCartService.addCartItem(null, reqVO);
        return ResultVO.success();
    }

    /**
     * 修改购物车项数量
     */
    @PutMapping("/item/{itemId}")
    @Operation(
            summary = "修改购物车项数量",
            description = "修改购物车中单个菜品的数量（需校验库存）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "购物车项不存在/库存不足")
            }
    )
    public ResultVO<?> updateCartItemQuantity(
            @Parameter(description = "购物车项ID", required = true, example = "1")
            @PathVariable Long itemId,
            @Parameter(description = "新数量", required = true, example = "2")
            @RequestParam Integer quantity) {
        shoppingCartService.updateCartItemQuantity(itemId, quantity);
        return ResultVO.success();
    }

    /**
     * 删除单个购物车项
     */
    @DeleteMapping("/item/{itemId}")
    @Operation(
            summary = "删除购物车项",
            description = "删除购物车中单个菜品",
            responses = {
                    @ApiResponse(responseCode = "200", description = "删除成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "购物车项不存在")
            }
    )
    public ResultVO<?> deleteCartItem(
            @Parameter(description = "购物车项ID", required = true, example = "1")
            @PathVariable Long itemId) {
        shoppingCartService.deleteCartItem(itemId);
        return ResultVO.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    @Operation(
            summary = "清空购物车",
            description = "清空当前登录用户的所有购物车项",
            responses = {
                    @ApiResponse(responseCode = "200", description = "清空成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "401", description = "用户未登录")
            }
    )
    public ResultVO<?> clearCart() {
        shoppingCartService.clearCart(null);
        return ResultVO.success();
    }
}