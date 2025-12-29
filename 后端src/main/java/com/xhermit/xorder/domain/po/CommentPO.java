package com.xhermit.xorder.domain.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 菜品评论PO（对应comment表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentPO {
    /**
     * 评论唯一ID（对应comment_id）
     */
    private Long commentId;

    /**
     * 被评论菜品ID（对应dish_id）
     */
    private Long dishId;

    /**
     * 评论用户ID（对应user_id）
     */
    private Long userId;

    /**
     * 评论内容（对应content）
     */
    private String content;

    /**
     * 评分（1-5星，对应score）
     */
    private Integer score;

    /**
     * 商家回复内容（对应reply_content）
     */
    private String replyContent;

    /**
     * 商家回复时间（对应reply_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime replyTime;

    /**
     * 评论时间（对应comment_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime commentTime;

    /**
     * 创建时间（对应create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间（对应update_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}