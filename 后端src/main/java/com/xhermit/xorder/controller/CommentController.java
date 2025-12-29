package com.xhermit.xorder.controller;

import com.xhermit.xorder.domain.vo.comment.CommentPageReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentPageResultVO;
import com.xhermit.xorder.domain.vo.comment.CommentReqVO;
import com.xhermit.xorder.domain.vo.comment.CommentRespVO;
import com.xhermit.xorder.domain.vo.common.PageRespVO;
import com.xhermit.xorder.domain.vo.common.ResultVO;
import com.xhermit.xorder.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评论模块Controller
 */
@RestController
@RequestMapping("/comment")
@Tag(name = "评论模块", description = "评论查询、新增、回复、删除接口")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 分页查询菜品评论
     */
    @PostMapping("/pageQuery")
    @Operation(
            summary = "分页查询评论",
            description = "根据菜品ID分页查询评论列表",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = CommentPageResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在/参数错误")
            }
    )
    public CommentPageResultVO pageQueryComment(
            @Parameter(description = "分页查询参数", required = true, schema = @Schema(implementation = CommentPageReqVO.class))
            @RequestBody CommentPageReqVO reqVO) {
        PageRespVO<CommentRespVO> pageResp = commentService.pageQueryComment(reqVO);
        CommentPageResultVO resultVO = new CommentPageResultVO();
        resultVO.setCode(200);
        resultVO.setMessage("操作成功");
        resultVO.setData(pageResp);
        return resultVO;
    }

    /**
     * 用户新增评论
     */
    @PostMapping("/add/{userId}")
    @Operation(
            summary = "新增评论",
            description = "用户对菜品评论，必填：菜品ID、评论内容、评分（1-5星）",
            responses = {
                    @ApiResponse(responseCode = "200", description = "评论成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "菜品不存在/评分非法")
            }
    )
    public ResultVO<?> addComment(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId,
            @Parameter(description = "评论参数", required = true, schema = @Schema(implementation = CommentReqVO.class))
            @RequestBody CommentReqVO reqVO) {
        commentService.addComment(userId, reqVO);
        return ResultVO.success();
    }

    /**
     * 商家回复评论
     */
    @PutMapping("/reply/{commentId}")
    @Operation(
            summary = "回复评论",
            description = "商家回复用户评论",
            responses = {
                    @ApiResponse(responseCode = "200", description = "回复成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "评论不存在")
            }
    )
    public ResultVO<?> replyComment(
            @Parameter(description = "评论ID", required = true, example = "1")
            @PathVariable Long commentId,
            @Parameter(description = "回复内容", required = true, example = "感谢您的评价！")
            @RequestParam String replyContent) {
        commentService.replyComment(commentId, replyContent);
        return ResultVO.success();
    }

    /**
     * 商家删除评论
     */
    @DeleteMapping("/{commentId}")
    @Operation(
            summary = "删除评论",
            description = "商家删除违规评论",
            responses = {
                    @ApiResponse(responseCode = "200", description = "删除成功",
                            content = @Content(schema = @Schema(implementation = ResultVO.class))),
                    @ApiResponse(responseCode = "400", description = "评论不存在")
            }
    )
    public ResultVO<?> deleteComment(
            @Parameter(description = "评论ID", required = true, example = "1")
            @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResultVO.success();
    }
}