package com.xhermit.xorder.domain.vo.order;

import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单详情查询响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "OrderDetailResultVO", description = "订单详情查询响应结果")
public class OrderDetailResultVO extends ResultVO<OrderRespVO> {
    // 继承自ResultVO，无需额外字段
}