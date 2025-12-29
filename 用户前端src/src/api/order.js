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
  
  // 创建订单
  createOrder(data) {
    return http.post(`/order/create`, data)
  },
  
  // 修改订单状态
  updateOrderStatus(orderId, status) {
    return http.put(`/order/status/${orderId}`, null, { params: { orderStatus: status } })
  },
  
  // 修改订单支付状态
  updatePayStatus(orderNo, payStatus) {
    return http.put(`/order/payStatus/${orderNo}`, null, { params: { payStatus } })
  }
}