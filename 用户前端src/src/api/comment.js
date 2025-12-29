import { http } from '../utils/request'

// 评论模块API
export const commentApi = {
  // 分页查询评论
  pageQueryComment(params) {
    return http.post('/comment/pageQuery', params)
  },
  
  // 新增评论
  addComment(userId, data) {
    return http.post(`/comment/add/${userId}`, data)
  },
  
  // 回复评论
  replyComment(commentId, replyContent) {
    return http.put(`/comment/reply/${commentId}`, { replyContent })
  },
  
  // 删除评论
  deleteComment(commentId) {
    return http.delete(`/comment/${commentId}`)
  }
}