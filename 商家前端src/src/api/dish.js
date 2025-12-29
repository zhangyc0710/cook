import request, { http } from '../utils/request'

// 菜品模块API
export const dishApi = {
  // 分页查询菜品
  getDishList(params) {
    return http.post('/dish/pageQuery', params)
  },
  
  // 根据ID获取菜品详情
  getDishDetail(dishId) {
    return http.get(`/dish/${dishId}`)
  },
  
  // 添加菜品
  addDish(data) {
    return http.post('/dish/add', data)
  },
  
  // 修改菜品信息
  updateDish(data) {
    return http.put('/dish/update', data)
  },
  
  // 更新菜品状态
  updateDishStatus(dishId, status) {
    return http.put(`/dish/status/${dishId}`, null, { params: { status } })
  },
  
  // 删除菜品
  deleteDish(dishId) {
    return http.delete(`/dish/${dishId}`)
  }
}