import { http } from '../utils/request'

// 订单模块API
export const orderApi = {
  // 分页查询订单
  pageQueryOrder(params) {
    return http.post('/order/pageQuery', params)
  },
  
  // 查询订单详情
  getOrderById(orderId) {
    return http.get(`/order/${orderId}`)
  },
  
  // 修改订单状态
  updateOrderStatus(orderId, status) {
    return http.put(`/order/status/${orderId}`, null, { params: { orderStatus: status } })
  }
}