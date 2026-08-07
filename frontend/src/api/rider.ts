import { apiClient, unwrap } from './client'
import type { Order, RiderInfo } from '../types'

export function getRiderProfile() {
  return unwrap<RiderInfo>(apiClient.get('/rider/profile'))
}

export function getRiderOrders() {
  return unwrap<Order[]>(apiClient.get('/rider/orders'))
}

export function getPendingPickOrders() {
  return unwrap<Order[]>(apiClient.get('/rider/orders/pending'))
}

export function acceptOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/rider/orders/${orderId}/accept`))
}

export function completeOrder(orderId: number) {
  return unwrap<boolean>(apiClient.patch(`/rider/orders/${orderId}/complete`))
}
