package com.xhermit.xorder.domain.vo.order;

import com.xhermit.xorder.domain.vo.common.PageReqVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 订单分页查询VO
 */
@Data
@EqualsAndHashCode(callSuper = true)

@Schema(name = "OrderPageReqVO", description = "订单分页查询参数")
public class OrderPageReqVO extends PageReqVO {
    /**
     * 用户ID（必传）
     */
    @Schema(description = "用户ID", example = "1", required = true)
    private Long userId;

    /**
     * 订单状态（可选）
     */
    @Schema(description = "订单状态", example = "0")
    private Integer orderStatus;

    /**
     * 开始日期（可选）
     */
    @Schema(description = "开始日期", example = "2023-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;

    /**
     * 结束日期（可选）
     */
    @Schema(description = "结束日期", example = "2023-12-31")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
}