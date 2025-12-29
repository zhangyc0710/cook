import { http } from '../utils/request'

// 用户模块API
export const userApi = {
  // 用户登录
  login(data) {
    return http.post('/user/login', data)
  },
  
  // 用户注册
  register(data) {
    return http.post('/user/register', data)
  },
  
  // 获取用户信息
  getUserInfo() {
    return http.get('/user/info')
  },
  
  // 更新用户信息
  updateBasicInfo(data) {
    return http.put('/user/info', data)
  },
  
  // 地址管理
  // 获取地址列表
  getAddresses() {
    return http.get('/user/addresses')
  },
  
  // 创建新地址
  createAddress(data) {
    return http.post('/user/addresses', data)
  },
  
  // 更新地址
  updateAddress(addressId, data) {
    return http.put(`/user/addresses/${addressId}`, data)
  },
  
  // 删除地址
  deleteAddress(addressId) {
    return http.delete(`/user/addresses/${addressId}`)
  },
  
  // 设置默认地址
  setDefaultAddress(addressId) {
    return http.put(`/user/addresses/${addressId}/default`)
  }
}