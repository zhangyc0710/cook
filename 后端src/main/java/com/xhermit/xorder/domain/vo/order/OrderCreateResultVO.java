package com.xhermit.xorder.domain.vo.order;

import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单创建响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "OrderCreateResultVO", description = "订单创建响应结果")
public class OrderCreateResultVO extends ResultVO<String> {
    // 继承自ResultVO，无需额外字段
}