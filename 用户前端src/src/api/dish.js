import { http } from '../utils/request'

// 菜品模块API
export const dishApi = {
  // 分页查询菜品
  pageQueryDish(params) {
    return http.post('/dish/pageQuery', params)
  },
  
  // 根据ID查询菜品详情
  getDishById(dishId) {
    return http.get(`/dish/${dishId}`)
  }
}