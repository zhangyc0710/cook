package com.xhermit.xorder.service;

import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.comment.CommentPageReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentRespVO;

/**
 * 评论服务接口
 */
public interface CommentService {
    /**
     * 分页查询菜品评论
     */
    PageRespVO<CommentRespVO> pageQueryComment(CommentPageReqVO reqVO);
    /**
     * 新增评论（用户）
     */
    void addComment(Long userId, CommentReqVO reqVO);

    /**
     * 商家回复评论
     */
    void replyComment(Long commentId, String replyContent);

    /**
     * 删除评论（商家）
     */
    void deleteComment(Long commentId);
}