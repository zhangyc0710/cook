package com.xhermit.xorder.domain.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通用分页请求VO
 */
@Data
@Schema(name = "PageReqVO", description = "通用分页请求参数")
public class PageReqVO {
    /**
     * 当前页码（默认1）
     */
    @Schema(description = "当前页码", example = "1")
    private Integer pageNum = 1;

    /**
     * 每页条数（默认10）
     */
    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;
}