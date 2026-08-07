import type { OrderStatus } from '../types'

const STATUS_LABELS: Record<OrderStatus, string> = {
  PENDING_PAY: '待付款',
  PENDING_ACCEPTANCE: '待接单',
  PREPARING: '备餐中',
  READY_FOR_PICKUP: '待取餐',
  DELIVERING: '派送中',
  DELIVERED: '已送达',
  COMPLETED: '已完成',
  CANCELLED_BY_CUSTOMER: '顾客已取消',
  CANCELLED_BY_MERCHANT: '商家已拒绝',
}

export function getOrderStatusLabel(status: OrderStatus): string {
  return STATUS_LABELS[status] ?? status
}

export function isActiveOrder(status: OrderStatus): boolean {
  return ![
    'COMPLETED',
    'CANCELLED_BY_CUSTOMER',
    'CANCELLED_BY_MERCHANT',
  ].includes(status)
}
