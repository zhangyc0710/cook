import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: '/api', // 后端API的基础URL，通过代理解决CORS问题
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 处理请求错误
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 统一处理响应数据
    const res = response.data
    
    // 如果响应码是401，处理未授权情况
    if (res.code === 401) {
      // 未授权，清除token并跳转到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
      return Promise.reject(new Error(res.message || '未登录或Token失效'))
    }
    
    // 如果响应码不是200，视为其他错误
    if (res.code !== 200) {
      // 可以在这里添加错误提示
      console.error('API错误:', res.message)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  error => {
    // 处理响应错误
    console.error('响应错误:', error)
    
    // 可以在这里添加错误提示
    let message = '网络错误'
    if (error.response) {
      const { status, data } = error.response
      message = data?.message || `请求失败（${status}）`
      
      // 处理特定状态码
      if (status === 401) {
        // 未授权，清除token并跳转到登录页
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      }
    }
    
    return Promise.reject(new Error(message))
  }
)

// 封装常用的请求方法
export const http = {
  get(url, params = {}, config = {}) {
    return request({
      url,
      method: 'get',
      params,
      ...config
    })
  },

  post(url, data = {}, config = {}) {
    return request({
      url,
      method: 'post',
      data,
      ...config
    })
  },

  put(url, data = {}, config = {}) {
    return request({
      url,
      method: 'put',
      data,
      ...config
    })
  },

  delete(url, params = {}, config = {}) {
    return request({
      url,
      method: 'delete',
      params,
      ...config
    })
  }
}

export default request