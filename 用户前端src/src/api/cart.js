import { http } from '../utils/request'

// 购物车模块API
export const cartApi = {
  // 查询用户购物车
  getCartByUserId() {
    return http.get(`/cart`)
  },
  
  // 加购菜品
  addCartItem(data) {
    return http.post(`/cart/add`, data)
  },
  
  // 修改购物车项数量
  updateCartItemQuantity(itemId, quantity) {
    return http.put(`/cart/item/${itemId}?quantity=${quantity}`)
  },
  
  // 删除单个购物车项
  deleteCartItem(itemId) {
    return http.delete(`/cart/item/${itemId}`)
  },
  
  // 清空购物车
  clearCart() {
    return http.delete(`/cart/clear`)
  }
}