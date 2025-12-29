package com.xhermit.xorder.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.xhermit.xorder.domain.po.CommentPO;
import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.comment.CommentPageReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentRespVO;
import com.xhermit.xorder.exception.BusinessException;
import com.xhermit.xorder.mapper.CommentMapper;
import com.xhermit.xorder.mapper.DishMapper;
import com.xhermit.xorder.mapper.SysUserMapper;
import com.xhermit.xorder.domain.po.DishPO;
import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.service.CommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 评论服务实现
 */
@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public PageRespVO<CommentRespVO> pageQueryComment(CommentPageReqVO reqVO) {
        // 1. 校验参数
        if (reqVO.getDishId() == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        // 分页参数合理化
        int pageNum = reqVO.getPageNum() < 1 ? 1 : reqVO.getPageNum();
        int pageSize = reqVO.getPageSize() > 100 ? 100 : reqVO.getPageSize();

        // 2. 分页查询评论
        PageHelper.startPage(pageNum, pageSize);
        List<CommentPO> commentPOList = commentMapper.selectByDishId(reqVO.getDishId());
        Page<CommentPO> commentPage = (Page<CommentPO>) commentPOList;

        // 3. PO转换为VO
        List<CommentRespVO> respVOList = commentPOList.stream().map(po -> {
            CommentRespVO respVO = new CommentRespVO();
            BeanUtils.copyProperties(po, respVO);

            // 菜品名称
            DishPO dishPO = dishMapper.selectById(po.getDishId());
            if (dishPO != null) {
                respVO.setDishName(dishPO.getDishName());
            }

            // 用户名（脱敏）
            SysUserPO userPO = sysUserMapper.selectById(po.getUserId());
            if (userPO != null) {
                respVO.setUserName(desensitizeUsername(userPO.getUsername()));
            }

            return respVO;
        }).collect(Collectors.toList());

        // 4. 封装分页结果
        return PageRespVO.build(pageNum, pageSize, commentPage.getTotal(), respVOList);
    }

    @Override
    public void addComment(Long userId, CommentReqVO reqVO) {
        // 1. 校验参数
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (reqVO.getDishId() == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        if (!StringUtils.hasText(reqVO.getContent())) {
            throw new BusinessException("评论内容不能为空");
        }
        if (reqVO.getScore() == null || reqVO.getScore() < 1 || reqVO.getScore() > 5) {
            throw new BusinessException("评分必须是1-5星");
        }

        // 2. 校验菜品是否存在
        DishPO dishPO = dishMapper.selectById(reqVO.getDishId());
        if (dishPO == null) {
            throw new BusinessException("菜品不存在");
        }

        // 3. 转换VO到PO
        CommentPO commentPO = new CommentPO();
        commentPO.setDishId(reqVO.getDishId());
        commentPO.setUserId(userId);
        commentPO.setContent(reqVO.getContent());
        commentPO.setScore(reqVO.getScore());

        // 4. 新增评论
        commentMapper.insert(commentPO);
    }

    @Override
    public void replyComment(Long commentId, String replyContent) {
        // 1. 校验参数
        if (commentId == null) {
            throw new BusinessException("评论ID不能为空");
        }
        if (!StringUtils.hasText(replyContent)) {
            throw new BusinessException("回复内容不能为空");
        }

        // 2. 校验评论是否存在
        CommentPO existPO = commentMapper.selectById(commentId); // 补充CommentMapper.selectById方法
        // CommentPO existPO = commentMapper.selectById(commentId);
        if (existPO == null) {
            throw new BusinessException("评论不存在");
        }

        // 3. 回复评论
        commentMapper.updateReply(commentId, replyContent, null);
    }

    @Override
    public void deleteComment(Long commentId) {
        // 1. 校验参数
        if (commentId == null) {
            throw new BusinessException("评论ID不能为空");
        }

        // 2. 校验评论是否存在
        // CommentPO existPO = commentMapper.selectById(commentId);
        // if (existPO == null) {
        //     throw new BusinessException("评论不存在");
        // }

        // 3. 删除评论
        commentMapper.deleteById(commentId);
    }

    // 用户名脱敏（取前2位+****）
    private String desensitizeUsername(String username) {
        if (username == null || username.length() <= 2) {
            return username + "****";
        }
        return username.substring(0, 2) + "****";
    }
}