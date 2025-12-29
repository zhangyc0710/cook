package com.xhermit.xorder.domain.vo.comment;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论分页响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "CommentPageResultVO", description = "评论分页响应结果")
public class CommentPageResultVO extends ResultVO<PageRespVO<CommentRespVO>> {
    // 继承自ResultVO，无需额外字段
}