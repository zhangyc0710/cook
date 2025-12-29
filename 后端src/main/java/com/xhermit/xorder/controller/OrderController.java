package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.domain.vo.order.OrderCreateResultVO;
import com.xhermit.xorder.domain.vo.order.OrderDetailResultVO;
import com.xhermit.xorder.domain.vo.order.OrderPageReqVO;
import com.xhermit.xorder.domain.vo.order.OrderPageResultVO;
import com.xhermit.xorder.domain.vo.order.OrderReqVO;
import com.xhermit.xorder.domain.vo.order.OrderRespVO;
import com.xhermit.xorder.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 订单模块Controller
 */
@RestController
@RequestMapping("/order")
@Tag(name = "订单模块", description = "订单创建、查询、状态修改、支付状态修改接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 用户分页查询订单列表
     */
    @PostMapping("/pageQuery")
    @Operation(
            summary = "分页查询订单",
            description = "用户分页查询自己的订单，可按状态筛选",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = OrderPageResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "参数错误")
            }
    )
    public OrderPageResultVO pageQueryOrder(
            @Parameter(description = "分页查询参数", required = true, schema = @Schema(implementation = OrderPageReqVO.class))
            @RequestBody OrderPageReqVO reqVO) {
        PageRespVO<OrderRespVO> pageResp = orderService.pageQueryOrder(reqVO);
        OrderPageResultVO resultVO = new OrderPageResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(pageResp);
        return resultVO;
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/{orderId}")
    @Operation(
            summary = "查询订单详情",
            description = "根据订单ID查询订单+订单项详情",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = OrderDetailResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "订单不存在")
            }
    )
    public OrderDetailResultVO getOrderById(
            @Parameter(description = "订单ID", required = true, example = "1")
            @PathVariable Long orderId) {
        OrderRespVO respVO = orderService.getOrderById(orderId);
        OrderDetailResultVO resultVO = new OrderDetailResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(respVO);
        return resultVO;
    }

    /**
     * 创建订单（下单）
     */
    @PostMapping("/create")
    @Operation(
            summary = "创建订单",
            description = "当前登录用户下单，自动扣减库存，返回订单编号",
            responses = {
                    @ApiResponse(responseCode = "200", description = "下单成功",
                            content = @Content(schema = @Schema(implementation = OrderCreateResultVO.class))),
                    @ApiResponse(responseCode = "401", description = "用户未登录"),
                    @ApiResponse(responseCode = "400", description = "库存不足/订单项为空")
            }
    )
    public OrderCreateResultVO createOrder(
            @Parameter(description = "下单参数", required = true, schema = @Schema(implementation = OrderReqVO.class))
            @RequestBody OrderReqVO reqVO) {
        String orderNo = orderService.createOrder(reqVO);
        OrderCreateResultVO resultVO = new OrderCreateResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(orderNo);
        return resultVO;
    }

    /**
     * 修改订单状态
     */
    @PutMapping("/status/{orderId}")
    @Operation(
            summary = "修改订单状态",
            description = "0=待支付，1=待接单，2=配送中，3=已完成，4=已取消",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "订单不存在/状态值非法")
            }
    )
    public ResultVO<?> updateOrderStatus(
            @Parameter(description = "订单ID", required = true, example = "1")
            @PathVariable Long orderId,
            @Parameter(description = "订单状态", required = true, example = "1")
            @RequestParam Integer orderStatus) {
        orderService.updateOrderStatus(orderId, orderStatus);
        return ResultVO.success();
    }

    /**
     * 修改支付状态
     */
    @PutMapping("/payStatus/{orderNo}")
    @Operation(
            summary = "修改支付状态",
            description = "0=未支付，1=已支付（支付成功后自动改为待接单）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "订单不存在/状态值非法")
            }
    )
    public ResultVO<?> updatePayStatus(
            @Parameter(description = "订单编号", required = true, example = "20251223100000123456")
            @PathVariable String orderNo,
            @Parameter(description = "支付状态", required = true, example = "1")
            @RequestParam Integer payStatus) {
        orderService.updatePayStatus(orderNo, payStatus);
        return ResultVO.success();
    }
}