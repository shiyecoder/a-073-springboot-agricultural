import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 创建 Axios 实例
 * baseURL 为空字符串，因为 Vite 已配置代理将 /api 转发到后端
 */
const service = axios.create({
  baseURL: '',
  timeout: 15000 // 请求超时时间：15秒
})

/**
 * 请求拦截器
 * 在每个请求发送前，自动在请求头中添加 Token（如果存在）
 */
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理后端返回的数据和错误
 */
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 如果后端返回的 code 不为 200，说明请求出错
    if (res.code && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // 401 表示未授权（Token 失效或未登录）
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    console.error('响应错误：', error)
    // HTTP 状态码为 401 时，清除登录信息并跳转到登录页
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络请求失败')
    }
    return Promise.reject(error)
  }
)

export default service
