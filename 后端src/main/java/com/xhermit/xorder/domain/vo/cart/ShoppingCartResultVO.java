package com.xhermit.xorder.domain.vo.cart;

import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 购物车查询响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "ShoppingCartResultVO", description = "购物车查询响应结果")
public class ShoppingCartResultVO extends ResultVO<ShoppingCartRespVO> {
    // 继承自ResultVO，无需额外字段
}