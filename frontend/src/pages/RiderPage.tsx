import { useEffect, useState } from 'react'
import {
  acceptOrder,
  completeOrder,
  getPendingPickOrders,
  getRiderOrders,
  getRiderProfile,
} from '../api/rider'
import { OrderCard } from '../components/OrderCard'
import type { Order, RiderInfo } from '../types'

type RiderTab = 'mine' | 'pending'

export function RiderPage() {
  const [tab, setTab] = useState<RiderTab>('pending')
  const [profile, setProfile] = useState<RiderInfo | null>(null)
  const [myOrders, setMyOrders] = useState<Order[]>([])
  const [pendingOrders, setPendingOrders] = useState<Order[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function load() {
    setError('')
    try {
      const [riderProfile, orders, pending] = await Promise.all([
        getRiderProfile(),
        getRiderOrders(),
        getPendingPickOrders(),
      ])
      setProfile(riderProfile)
      setMyOrders(orders)
      setPendingOrders(pending)
    } catch (err) {
      setError(err instanceof Error ? err.message : '加载失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  if (loading) return <div className="page-loading">加载中...</div>

  return (
    <div className="page">
      <div className="page-header">
        <h1>骑手中心</h1>
        {profile && (
          <p className="page-desc">
            骑手 #{profile.riderId} · {profile.riderName}。您仍可通过首页正常点餐。
          </p>
        )}
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="tabs">
        <button
          type="button"
          className={tab === 'pending' ? 'tab active' : 'tab'}
          onClick={() => setTab('pending')}
        >
          待取餐 ({pendingOrders.length})
        </button>
        <button
          type="button"
          className={tab === 'mine' ? 'tab active' : 'tab'}
          onClick={() => setTab('mine')}
        >
          我的配送
        </button>
      </div>

      {tab === 'pending' && (
        <div className="order-list">
          {pendingOrders.length === 0 ? (
            <p className="empty">暂无待取餐订单</p>
          ) : (
            pendingOrders.map((order) => (
              <OrderCard
                key={order.orderId}
                order={order}
                actions={
                  <button
                    type="button"
                    className="btn-primary"
                    onClick={async () => {
                      await acceptOrder(order.orderId)
                      load()
                    }}
                  >
                    接单配送
                  </button>
                }
              />
            ))
          )}
        </div>
      )}

      {tab === 'mine' && (
        <div className="order-list">
          {myOrders.length === 0 ? (
            <p className="empty">暂无配送订单</p>
          ) : (
            myOrders.map((order) => (
              <OrderCard
                key={order.orderId}
                order={order}
                actions={
                  order.status === 'DELIVERING' ? (
                    <button
                      type="button"
                      className="btn-primary"
                      onClick={async () => {
                        await completeOrder(order.orderId)
                        load()
                      }}
                    >
                      确认送达
                    </button>
                  ) : undefined
                }
              />
            ))
          )}
        </div>
      )}
    </div>
  )
}
