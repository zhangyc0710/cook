package com.xhermit.xorder.domain.vo.comment;

import com.xhermit.xorder.domain.vo.common.PageReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论分页查询VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "CommentPageReqVO", description = "评论分页查询参数")
public class CommentPageReqVO extends PageReqVO {
    /**
     * 菜品ID（必传）
     */
    @Schema(description = "菜品ID", example = "1", required = true)
    private Long dishId;
}