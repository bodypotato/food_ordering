import { apiClient, unwrap } from './client'
import type { Goods, Order, Store } from '../types'

export function getMyStores() {
  return unwrap<Store[]>(apiClient.get('/merchant/stores/mine'))
}

export function getStoreGoods(storeId: number) {
  return unwrap<Goods[]>(apiClient.get(`/merchant/stores/${storeId}/goods`))
}

export function getStoreOrders(storeId: number) {
  return unwrap<Order[]>(apiClient.get(`/merchant/stores/${storeId}/orders`))
}

export function getPendingOrders(storeId: number) {
  return unwrap<Order[]>(apiClient.get(`/merchant/stores/${storeId}/orders/pending`))
}

export function addStore(storeName: string, storeAddress: string) {
  return unwrap<boolean>(apiClient.post('/merchant/stores', { storeName, storeAddress }))
}

export function addGoods(data: {
  goodsName: string
  goodsPrice: number
  storeId: number
  types?: number[]
}) {
  return unwrap<boolean>(apiClient.post('/merchant/goods', data))
}

export function acceptOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/merchant/orders/${orderId}/accept`))
}

export function refuseOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/merchant/orders/${orderId}/refuse`))
}

export function completeOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/merchant/orders/${orderId}/complete`))
}

export function editStore(storeId: number, storeName: string, storeAddress: string) {
  return unwrap<boolean>(
    apiClient.put(`/merchant/stores/${storeId}`, { storeName, storeAddress }),
  )
}

export function deleteStore(storeId: number) {
  return unwrap<boolean>(apiClient.delete(`/merchant/stores/${storeId}`))
}

export function logoutMerchant(userPassword: string) {
  return unwrap<boolean>(apiClient.post('/merchant/logout', { userPassword }))
}
