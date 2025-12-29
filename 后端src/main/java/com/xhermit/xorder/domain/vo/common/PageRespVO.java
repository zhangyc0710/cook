package com.xhermit.xorder.domain.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

/**
 * 通用分页返回VO
 * @param <T> 数据类型（如菜品、订单、评论等）
 */
@Data
@Schema(name = "PageRespVO", description = "通用分页返回参数")
public class PageRespVO<T> {
    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private Integer pageNum;

    /**
     * 每页条数
     */
    @Schema(description = "每页条数", example = "10")
    private Integer pageSize;

    /**
     * 总记录数
     */
    @Schema(description = "总记录数", example = "100")
    private Long total;

    /**
     * 总页数
     */
    @Schema(description = "总页数", example = "10")
    private Integer pages;

    /**
     * 分页数据列表
     */
    @Schema(description = "分页数据列表")
    private List<T> list;

    // 静态构造方法（简化创建）
    public static <T> PageRespVO<T> build(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        PageRespVO<T> pageResp = new PageRespVO<>();
        pageResp.setPageNum(pageNum);
        pageResp.setPageSize(pageSize);
        pageResp.setTotal(total);
        pageResp.setPages((int) Math.ceil((double) total / pageSize)); // 计算总页数
        pageResp.setList(list);
        return pageResp;
    }
}