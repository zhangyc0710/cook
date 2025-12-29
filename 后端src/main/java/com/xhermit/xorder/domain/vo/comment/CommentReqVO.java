package com.xhermit.xorder.domain.vo.comment;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
//import javax.validation.constraints.NotBlank;
//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.Positive;
//import javax.validation.constraints.PositiveOrZero;

/**
 * 评论/回复请求VO
 */
@Data
@Schema(name = "CommentReqVO",description = "用户评论/回复请求参数")
public class CommentReqVO {
//    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID", required = true, example = "1")
    private Long dishId; // 菜品ID

//    @NotBlank(message = "评论内容不能为空")
    @Schema(description = "评论内容", required = true, example = "这个菜品太好吃了")
    private String content; // 评论内容

//    @PositiveOrZero(message = "评分只能是0-5星")
//    @Positive(message = "评分不能为空")
    @Schema(description = "评分", required = true, example = "5")
    private Integer score; // 评分（1-5星）

    // 商家回复专用字段
    @Schema(description = "被回复的评论ID", example = "1")
    private Long commentId; // 被回复的评论ID（仅商家回复时传）
    @Schema(description = "商家回复内容", example = "感谢您的评价")
    private String replyContent; // 回复内容（仅商家回复时传）
}