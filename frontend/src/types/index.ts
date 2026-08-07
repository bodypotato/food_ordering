export type UserRole = 'customer' | 'merchant' | 'rider' | 'admin'

export interface ResultCode {
  code: number
  msg: string
}

/** 后端 Jackson 默认把 enum 序列化为字符串，如 "SUCCESS" */
export type ResultCodeValue = ResultCode | string

export interface ApiResult<T> {
  resultCode: ResultCodeValue
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  pages: number
  current: number
  size: number
}

export interface UserProfile {
  userName: string
  userEmail: string
  userRole: UserRole
  userBalance: number
  userLoan: number
  userPhone: string
}

export interface Goods {
  goodsId: number
  goodsName: string
  goodsPrice: number
  storeName: string
}

export interface Store {
  storeId: number
  storeName: string
  storeAddress: string
}

export interface OrderItem {
  goodsName: string
  goodsPrice: number
  goodsQuantity: number
  storeName: string
}

export interface RiderInfo {
  riderId: number
  riderName: string
}

export type OrderStatus =
  | 'PENDING_PAY'
  | 'PENDING_ACCEPTANCE'
  | 'PREPARING'
  | 'READY_FOR_PICKUP'
  | 'DELIVERING'
  | 'DELIVERED'
  | 'COMPLETED'
  | 'CANCELLED_BY_CUSTOMER'
  | 'CANCELLED_BY_MERCHANT'

export interface Order {
  orderId: number
  goodsMsg: OrderItem[]
  riderMsg: RiderInfo | null
  orderSumPrice: number
  riderServiceFee: number
  createTime: string
  deliveredTime: string | null
  completeTime: string | null
  deliverAddress: string
  status: OrderStatus
}

export interface CartItem {
  goodsId: number
  goodsName: string
  goodsPrice: number
  goodsQuantity: number
  storeId: number
  storeName: string
}
