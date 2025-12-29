package com.xhermit.xorder.mapper;

import com.xhermit.xorder.domain.po.CommentPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper（核心：新增、查询、商家回复）
 */
@Mapper
public interface CommentMapper {
    /**
     * 分页查询菜品评论（PageHelper分页）
     */
    List<CommentPO> selectByDishId(@Param("dishId") Long dishId);
    CommentPO selectById(@Param("commentId") Long commentId);
    /**
     * 新增评论（用户/商家都能评论）
     */
    int insert(CommentPO commentPO);

    /**
     * 商家回复评论
     */
    int updateReply(@Param("commentId") Long commentId,
                    @Param("replyContent") String replyContent,
                    @Param("replyTime") String replyTime);

    /**
     * 删除评论（商家删除违规评论）
     */
    int deleteById(@Param("commentId") Long commentId);
}