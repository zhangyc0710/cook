package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.domain.vo.dish.DishDetailResultVO;
import com.xhermit.xorder.domain.vo.dish.DishPageReqVO;
import com.xhermit.xorder.domain.vo.dish.DishPageResultVO;
import com.xhermit.xorder.domain.vo.dish.DishReqVO;
import com.xhermit.xorder.domain.vo.dish.DishRespVO;
import com.xhermit.xorder.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 菜品模块Controller
 */
@RestController
@RequestMapping("/dish")
@Tag(name = "菜品模块", description = "菜品查询、新增、修改、上下架接口")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 商家分页查询菜品列表
     */
    @PostMapping("/pageQuery")
    @Operation(
            summary = "分页查询菜品",
            description = "商家分页查询自己的菜品，可按分类/状态筛选",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = DishPageResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "参数错误")
            }
    )
    public DishPageResultVO pageQueryDish(
            @Parameter(description = "分页查询参数", required = true, schema = @Schema(implementation = DishPageReqVO.class))
            @RequestBody DishPageReqVO reqVO) {
        PageRespVO<DishRespVO> pageResp = dishService.pageQueryDish(reqVO);
        DishPageResultVO resultVO = new DishPageResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(pageResp);
        return resultVO;
    }

    /**
     * 根据菜品ID查询菜品
     */
    @GetMapping("/{dishId}")
    @Operation(
            summary = "查询菜品详情",
            description = "根据菜品ID查询菜品完整信息",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = DishDetailResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在")
            }
    )
    public DishDetailResultVO getDishById(
            @Parameter(description = "菜品ID", required = true, example = "1")
            @PathVariable Long dishId) {
        DishRespVO respVO = dishService.getDishById(dishId);
        DishDetailResultVO resultVO = new DishDetailResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(respVO);
        return resultVO;
    }

    /**
     * 新增菜品
     */
    @PostMapping("/add")
    @Operation(
            summary = "新增菜品",
            description = "商家新增菜品，必填：商家ID、菜品名称、单价、库存",
            responses = {
                    @ApiResponse(responseCode = "200", description = "新增成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "参数缺失/非法")
            }
    )
    public ResultVO<?> addDish(
            @Parameter(description = "新增菜品参数", required = true, schema = @Schema(implementation = DishReqVO.class))
            @RequestBody DishReqVO reqVO) {
        dishService.addDish(reqVO);
        return ResultVO.success();
    }

    /**
     * 修改菜品信息
     */
    @PutMapping("/update")
    @Operation(
            summary = "修改菜品",
            description = "商家修改自己的菜品信息（不含库存/状态）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在/参数错误")
            }
    )
    public ResultVO<?> updateDish(
            @Parameter(description = "修改菜品参数", required = true, schema = @Schema(implementation = DishReqVO.class))
            @RequestBody DishReqVO reqVO) {
        dishService.updateDish(reqVO);
        return ResultVO.success();
    }

    /**
     * 修改菜品上下架状态
     */
    @PutMapping("/status/{dishId}")
    @Operation(
            summary = "修改菜品状态",
            description = "0=下架，1=上架",
            responses = {
                    @ApiResponse(responseCode = "200", description = "修改成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在/状态值非法")
            }
    )
    public ResultVO<?> updateDishStatus(
            @Parameter(description = "菜品ID", required = true, example = "1")
            @PathVariable Long dishId,
            @Parameter(description = "状态（0=下架，1=上架）", required = true, example = "1")
            @RequestParam Integer status) {
        dishService.updateDishStatus(dishId, status);
        return ResultVO.success();
    }

    /**
     * 删除菜品
     */
    @DeleteMapping("/{dishId}")
    @Operation(
            summary = "删除菜品",
            description = "商家删除自己的菜品（物理删除）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "删除成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在")
            }
    )
    public ResultVO<?> deleteDish(
            @Parameter(description = "菜品ID", required = true, example = "1")
            @PathVariable Long dishId) {
        dishService.deleteDish(dishId);
        return ResultVO.success();
    }
}