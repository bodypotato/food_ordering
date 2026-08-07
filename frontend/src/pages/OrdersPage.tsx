import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import {
  cancelOrder,
  completeOrder,
  getOrders,
  payOrder,
} from '../api/customer'
import { OrderCard } from '../components/OrderCard'
import type { Order } from '../types'

export function OrdersPage() {
  const location = useLocation()
  const [orders, setOrders] = useState<Order[]>([])
  const [activeOnly, setActiveOnly] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState(
    (location.state as { message?: string })?.message ?? '',
  )

  async function load() {
    setLoading(true)
    setError('')
    try {
      const data = await getOrders(activeOnly || undefined)
      setOrders(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : '加载失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [activeOnly])

  async function handlePay(orderId: number) {
    const password = window.prompt('请输入支付密码')
    if (!password) return
    try {
      await payOrder(orderId, password)
      setMessage('支付成功')
      load()
    } catch (err) {
      alert(err instanceof Error ? err.message : '支付失败')
    }
  }

  async function handleCancel(orderId: number) {
    if (!window.confirm('确定取消该订单？')) return
    try {
      await cancelOrder(orderId)
      load()
    } catch (err) {
      alert(err instanceof Error ? err.message : '取消失败')
    }
  }

  async function handleComplete(orderId: number) {
    if (!window.confirm('确认已收到商品？')) return
    try {
      await completeOrder(orderId)
      load()
    } catch (err) {
      alert(err instanceof Error ? err.message : '操作失败')
    }
  }

  return (
    <div className="page">
      <div className="page-header row">
        <div>
          <h1>我的订单</h1>
          <p className="page-desc">顾客功能对所有身份开放，商家和骑手也可以正常点餐。</p>
        </div>
        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={activeOnly}
            onChange={(e) => setActiveOnly(e.target.checked)}
          />
          仅显示进行中
        </label>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}
      {loading && <div className="page-loading">加载中...</div>}

      {!loading && orders.length === 0 && <p className="empty">暂无订单</p>}

      <div className="order-list">
        {orders.map((order) => (
          <OrderCard
            key={order.orderId}
            order={order}
            actions={
              <>
                {order.status === 'PENDING_PAY' && (
                  <button type="button" className="btn-primary" onClick={() => handlePay(order.orderId)}>
                    付款
                  </button>
                )}
                {order.status === 'PENDING_PAY' && (
                  <button type="button" className="btn-secondary" onClick={() => handleCancel(order.orderId)}>
                    取消
                  </button>
                )}
                {order.status === 'DELIVERED' && (
                  <button type="button" className="btn-primary" onClick={() => handleComplete(order.orderId)}>
                    确认收货
                  </button>
                )}
              </>
            }
          />
        ))}
      </div>
    </div>
  )
}
