import axios from 'axios'
import type { ApiResult, ResultCodeValue } from '../types'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? '/api'

export const apiClient = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.dispatchEvent(new Event('auth:logout'))
    }
    return Promise.reject(error)
  },
)

const SUCCESS_ENUMS = new Set(['SUCCESS', 'CREATE_SUCCESS', 'DELETE_SUCCESS'])

const ERROR_MESSAGES: Record<string, string> = {
  BAD_REQUEST: '请求参数错误',
  INSUFFICIENT_BALANCE: '余额不足',
  UNAUTHORIZED: '未登录或登录已过期',
  EMAIL_PASSWORD_ERROR: '邮箱或密码错误',
  FORBIDDEN: '无权限',
  USER_NOT_FOUND: '用户不存在',
  STORE_NOT_FOUND: '店铺不存在',
  GOODS_NOT_FOUND: '商品不存在',
  ORDER_NOT_FOUND: '订单不存在',
  EMAIL_CONFLICT: '邮箱已被注册',
  STORE_CONFLICT: '店铺名称或地址已存在',
  RIDER_CONFLICT: '您已是骑手',
  GOODS_CONFLICT: '商品已存在',
  ORDER_STATUS_ERROR: '订单状态异常',
  SQL_ERROR: '数据库错误',
  SYSTEM_ERROR: '系统错误，请稍后重试',
}

function isSuccessResult(resultCode: ResultCodeValue): boolean {
  if (typeof resultCode === 'string') {
    return SUCCESS_ENUMS.has(resultCode)
  }
  return resultCode.code === 200 || resultCode.code === 201 || resultCode.code === 204
}

function getResultMessage(resultCode: ResultCodeValue): string {
  if (typeof resultCode === 'string') {
    return ERROR_MESSAGES[resultCode] ?? resultCode
  }
  return ERROR_MESSAGES[resultCode.msg] ?? resultCode.msg
}

function extractError(error: unknown): string {
  if (error && typeof error === 'object' && 'response' in error) {
    const response = (error as { response?: { data?: ApiResult<unknown> } }).response
    const resultCode = response?.data?.resultCode
    if (resultCode) return getResultMessage(resultCode)
    if (response?.data && typeof response.data === 'object' && 'message' in response.data) {
      return String((response.data as { message: string }).message)
    }
  }
  if (axios.isAxiosError(error)) {
    if (error.code === 'ERR_NETWORK') {
      return '无法连接后端，请确认虚拟机 Spring Boot 已启动且地址正确'
    }
    if (error.message) return error.message
  }
  if (error instanceof Error && error.message) return error.message
  return '请求失败'
}

export async function unwrap<T>(promise: Promise<{ data: ApiResult<T> }>): Promise<T> {
  try {
    const { data } = await promise
    if (!isSuccessResult(data.resultCode)) {
      throw new Error(getResultMessage(data.resultCode))
    }
    return data.data
  } catch (error) {
    if (error instanceof Error && error.message && !axios.isAxiosError(error)) {
      throw error
    }
    throw new Error(extractError(error))
  }
}
