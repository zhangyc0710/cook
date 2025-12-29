import request, { http } from '../utils/request'

// 用户模块API
export const userApi = {
  // 用户登录
  login(data) {
    return http.post('/user/login', data)
  },
  
  // 商家登录
  merchantLogin(data) {
    return http.post('/user/merchant/login', data)
  },
  
  // 获取用户信息
  getUserInfo() {
    return http.get('/user/info')
  },
  
  // 用户注册
  register(data) {
    return http.post('/user/register', data)
  },
  
  // 修改用户信息
  updateUserInfo(data) {
    return http.put('/user/update', data)
  },
  
  // 修改密码
  changePassword(data) {
    return http.put('/user/changePassword', data)
  },
  
  // 退出登录
  logout() {
    return http.post('/user/logout')
  }
}