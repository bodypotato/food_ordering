import { apiClient, unwrap } from './client'
import type { Goods, Order, PageResult, Store, UserProfile } from '../types'

export function getProfile() {
  return unwrap<UserProfile>(apiClient.get('/customer/profile'))
}

export function searchGoods(keyword = '', currentPage = 1, pageSize = 10) {
  return unwrap<PageResult<Goods>>(
    apiClient.get('/customer/goods', { params: { keyword, currentPage, pageSize } }),
  )
}

export function searchStores(keyword = '', currentPage = 1, pageSize = 10) {
  return unwrap<PageResult<Store>>(
    apiClient.get('/customer/stores', { params: { keyword, currentPage, pageSize } }),
  )
}

export function getStoreGoods(storeId: number) {
  return unwrap<Goods[]>(apiClient.get(`/customer/stores/${storeId}/goods`))
}

export function getOrders(activeOnly?: boolean) {
  return unwrap<Order[]>(apiClient.get('/customer/orders', { params: { activeOnly } }))
}

export function placeOrder(data: {
  deliverAddress: string
  storeId: number
  goodsMsg: { goodsId: number; goodsQuantity: number }[]
}) {
  return unwrap<boolean>(apiClient.post('/customer/orders', data))
}

export function payOrder(orderId: number, userPassword: string) {
  return unwrap<boolean>(
    apiClient.post(`/customer/orders/${orderId}/payment`, { userPassword }),
  )
}

export function cancelOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/customer/orders/${orderId}/cancel`))
}

export function completeOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/customer/orders/${orderId}/complete`))
}

export function updatePassword(oldPassword: string, newPassword: string) {
  return unwrap<boolean>(
    apiClient.patch('/customer/password', { oldPassword, newPassword }),
  )
}

export function updateName(newName: string) {
  return unwrap<UserProfile>(
    apiClient.patch('/customer/name', null, { params: { newName } }),
  )
}
