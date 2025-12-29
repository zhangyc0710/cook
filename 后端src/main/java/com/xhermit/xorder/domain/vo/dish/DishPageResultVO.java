package com.xhermit.xorder.domain.vo.dish;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜品分页查询响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "DishPageResultVO", description = "菜品分页查询响应结果")
public class DishPageResultVO extends ResultVO<PageRespVO<DishRespVO>> {
    // 继承自ResultVO，无需额外字段
}