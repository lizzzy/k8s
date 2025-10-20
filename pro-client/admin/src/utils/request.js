import axios from 'axios'
import { ElMessage } from 'element-plus'

// 根据环境变量决定 baseURL
const getBaseURL = () => {
  // 如果使用代理，返回 /api
  if (import.meta.env.VITE_USE_PROXY === 'true') {
    return '/api'
  }
  // 否则直接使用配置的接口地址
  return import.meta.env.VITE_API_BASE_URL
}

// 创建 axios 实例
const service = axios.create({
  baseURL: getBaseURL(),
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 可以在这里添加 token
    // const token = localStorage.getItem('token')
    // if (token) {
    //   config.headers['Authorization'] = `Bearer ${token}`
    // }

    // 打印请求信息（开发环境）
    if (import.meta.env.MODE === 'development') {
      console.log('请求地址：', config.baseURL + config.url)
      console.log('请求参数：', config.params || config.data)
    }

    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data

    // 打印响应信息（开发环境）
    if (import.meta.env.MODE === 'development') {
      console.log('响应数据：', res)
    }

    // 处理不同的响应码
    if (res.code === 404) {
      // 未找到数据，不显示错误提示，让组件自己处理
      return res
    } else if (res.code === 500) {
      // 服务器错误
      ElMessage.error(res.msg || '服务器错误')
      return Promise.reject(res)
    }

    return res
  },
  error => {
    console.error('响应错误：', error)

    // 根据错误状态码显示不同消息
    let message = '请求失败'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未授权，请重新登录'
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求地址不存在'
          break
        case 500:
          message = '服务器错误'
          break
        default:
          message = `错误代码：${error.response.status}`
      }
    } else if (error.request) {
      message = '网络连接失败，请检查网络'
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
