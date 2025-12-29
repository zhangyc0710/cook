package com.xhermit.xorder.domain.vo.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论返回VO（前端展示）
 */
@Data
@Schema(name = "CommentRespVO", description = "评论返回参数")
public class CommentRespVO {
    @Schema(description = "评论ID", example = "1", required = true)
    private Long commentId;       // 评论ID
    @Schema(description = "用户ID", example = "1", required = true)
    private Long dishId;          // 菜品ID

    @Schema(description = "菜品名称", example = "鱼香肉丝")
    private String dishName;      // 菜品名称（扩展字段）
    @Schema(description = "用户昵称", example = "xhermit")
    private String userName;      // 评论用户昵称（脱敏）
    @Schema(description = "评论内容", example = "这个菜品真不错")
    private String content;       // 评论内容
    @Schema(description = "评分", example = "5", required = true)
    private Integer score;        // 评分
    @Schema(description = "商家回复", example = "感谢您的评价")
    private String replyContent;  // 商家回复
    @Schema(description = "回复时间", example = "2023-05-01 12:00:00")
    private LocalDateTime replyTime; // 回复时间
    @Schema(description = "评论时间", example = "2023-05-01 12:00:00")
    private LocalDateTime commentTime; // 评论时间
}