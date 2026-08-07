import { type FormEvent, useEffect, useState } from 'react'
import {
  acceptOrder,
  addGoods,
  addStore,
  completeOrder,
  deleteStore,
  editStore,
  getMyStores,
  getPendingOrders,
  getStoreGoods,
  getStoreOrders,
  refuseOrder,
} from '../api/merchant'
import { OrderCard } from '../components/OrderCard'
import type { Goods, Order, Store } from '../types'

type MerchantTab = 'stores' | 'goods' | 'orders' | 'pending'

export function MerchantPage() {
  const [stores, setStores] = useState<Store[]>([])
  const [selectedStoreId, setSelectedStoreId] = useState<number | null>(null)
  const [goods, setGoods] = useState<Goods[]>([])
  const [orders, setOrders] = useState<Order[]>([])
  const [pendingOrders, setPendingOrders] = useState<Order[]>([])
  const [tab, setTab] = useState<MerchantTab>('stores')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const [newStore, setNewStore] = useState({ storeName: '', storeAddress: '' })
  const [editStoreForm, setEditStoreForm] = useState({ storeName: '', storeAddress: '' })
  const [newGoods, setNewGoods] = useState({ goodsName: '', goodsPrice: '' })

  async function loadStores() {
    const data = await getMyStores()
    setStores(data)
    if (data.length > 0 && !selectedStoreId) {
      setSelectedStoreId(data[0].storeId)
    }
  }

  useEffect(() => {
    loadStores()
      .catch((err) => setError(err instanceof Error ? err.message : '加载失败'))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!selectedStoreId) return
    const storeId = selectedStoreId
    async function loadStoreData() {
      try {
        const [goodsData, ordersData, pendingData] = await Promise.all([
          getStoreGoods(storeId),
          getStoreOrders(storeId),
          getPendingOrders(storeId),
        ])
        setGoods(goodsData)
        setOrders(ordersData)
        setPendingOrders(pendingData)
        const store = stores.find((s) => s.storeId === selectedStoreId)
        if (store) {
          setEditStoreForm({ storeName: store.storeName, storeAddress: store.storeAddress })
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : '加载店铺数据失败')
      }
    }
    loadStoreData()
  }, [selectedStoreId, stores])

  async function handleAddStore(e: FormEvent) {
    e.preventDefault()
    try {
      await addStore(newStore.storeName, newStore.storeAddress)
      setMessage('店铺创建成功')
      setNewStore({ storeName: '', storeAddress: '' })
      await loadStores()
    } catch (err) {
      setError(err instanceof Error ? err.message : '创建失败')
    }
  }

  async function handleEditStore(e: FormEvent) {
    e.preventDefault()
    if (!selectedStoreId) return
    try {
      await editStore(selectedStoreId, editStoreForm.storeName, editStoreForm.storeAddress)
      setMessage('店铺信息已更新')
      await loadStores()
    } catch (err) {
      setError(err instanceof Error ? err.message : '更新失败')
    }
  }

  async function handleDeleteStore() {
    if (!selectedStoreId) return
    if (!window.confirm('确定删除该店铺？所有商品将被删除。')) return
    try {
      await deleteStore(selectedStoreId)
      setMessage('店铺已删除')
      setSelectedStoreId(null)
      await loadStores()
    } catch (err) {
      setError(err instanceof Error ? err.message : '删除失败')
    }
  }

  async function handleAddGoods(e: FormEvent) {
    e.preventDefault()
    if (!selectedStoreId) return
    try {
      await addGoods({
        goodsName: newGoods.goodsName,
        goodsPrice: Number(newGoods.goodsPrice),
        storeId: selectedStoreId,
      })
      setMessage('商品添加成功')
      setNewGoods({ goodsName: '', goodsPrice: '' })
      const goodsData = await getStoreGoods(selectedStoreId)
      setGoods(goodsData)
    } catch (err) {
      setError(err instanceof Error ? err.message : '添加失败')
    }
  }

  async function refreshOrders() {
    if (!selectedStoreId) return
    const [ordersData, pendingData] = await Promise.all([
      getStoreOrders(selectedStoreId),
      getPendingOrders(selectedStoreId),
    ])
    setOrders(ordersData)
    setPendingOrders(pendingData)
  }

  if (loading) return <div className="page-loading">加载中...</div>

  return (
    <div className="page">
      <div className="page-header">
        <h1>商家中心</h1>
        <p className="page-desc">管理您的店铺、商品和订单。您仍可通过首页继续点餐。</p>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="tabs">
        {(['stores', 'goods', 'orders', 'pending'] as MerchantTab[]).map((t) => (
          <button
            key={t}
            type="button"
            className={tab === t ? 'tab active' : 'tab'}
            onClick={() => setTab(t)}
          >
            {t === 'stores' && '店铺管理'}
            {t === 'goods' && '商品管理'}
            {t === 'orders' && '全部订单'}
            {t === 'pending' && `待接单 (${pendingOrders.length})`}
          </button>
        ))}
      </div>

      {stores.length > 0 && (
        <div className="store-selector">
          <label>
            选择店铺
            <select
              value={selectedStoreId ?? ''}
              onChange={(e) => setSelectedStoreId(Number(e.target.value))}
            >
              {stores.map((s) => (
                <option key={s.storeId} value={s.storeId}>
                  {s.storeName}
                </option>
              ))}
            </select>
          </label>
        </div>
      )}

      {tab === 'stores' && (
        <div className="merchant-section">
          <section className="profile-card">
            <h2>新建店铺</h2>
            <form onSubmit={handleAddStore} className="stack-form">
              <input
                placeholder="店铺名称"
                value={newStore.storeName}
                onChange={(e) => setNewStore({ ...newStore, storeName: e.target.value })}
                required
              />
              <input
                placeholder="店铺地址"
                value={newStore.storeAddress}
                onChange={(e) => setNewStore({ ...newStore, storeAddress: e.target.value })}
                required
              />
              <button type="submit" className="btn-primary">
                创建店铺
              </button>
            </form>
          </section>

          {selectedStoreId && (
            <section className="profile-card">
              <h2>编辑当前店铺</h2>
              <form onSubmit={handleEditStore} className="stack-form">
                <input
                  value={editStoreForm.storeName}
                  onChange={(e) => setEditStoreForm({ ...editStoreForm, storeName: e.target.value })}
                  required
                />
                <input
                  value={editStoreForm.storeAddress}
                  onChange={(e) =>
                    setEditStoreForm({ ...editStoreForm, storeAddress: e.target.value })
                  }
                  required
                />
                <div className="btn-row">
                  <button type="submit" className="btn-secondary">
                    保存修改
                  </button>
                  <button type="button" className="btn-danger" onClick={handleDeleteStore}>
                    删除店铺
                  </button>
                </div>
              </form>
            </section>
          )}
        </div>
      )}

      {tab === 'goods' && selectedStoreId && (
        <section className="profile-card">
          <h2>添加商品</h2>
          <form onSubmit={handleAddGoods} className="stack-form">
            <input
              placeholder="商品名称"
              value={newGoods.goodsName}
              onChange={(e) => setNewGoods({ ...newGoods, goodsName: e.target.value })}
              required
            />
            <input
              type="number"
              step="0.01"
              min="0"
              placeholder="价格"
              value={newGoods.goodsPrice}
              onChange={(e) => setNewGoods({ ...newGoods, goodsPrice: e.target.value })}
              required
            />
            <button type="submit" className="btn-primary">
              添加商品
            </button>
          </form>
          <h3>商品列表</h3>
          <ul className="simple-list">
            {goods.map((g) => (
              <li key={g.goodsId}>
                {g.goodsName} — ¥{Number(g.goodsPrice).toFixed(2)}
              </li>
            ))}
          </ul>
        </section>
      )}

      {tab === 'orders' && (
        <div className="order-list">
          {orders.map((order) => (
            <OrderCard
              key={order.orderId}
              order={order}
              actions={
                order.status === 'PREPARING' ? (
                  <button
                    type="button"
                    className="btn-primary"
                    onClick={async () => {
                      await completeOrder(order.orderId)
                      refreshOrders()
                    }}
                  >
                    备餐完成
                  </button>
                ) : undefined
              }
            />
          ))}
        </div>
      )}

      {tab === 'pending' && (
        <div className="order-list">
          {pendingOrders.length === 0 ? (
            <p className="empty">暂无待接单订单</p>
          ) : (
            pendingOrders.map((order) => (
              <OrderCard
                key={order.orderId}
                order={order}
                actions={
                  <>
                    <button
                      type="button"
                      className="btn-primary"
                      onClick={async () => {
                        await acceptOrder(order.orderId)
                        refreshOrders()
                      }}
                    >
                      接单
                    </button>
                    <button
                      type="button"
                      className="btn-danger"
                      onClick={async () => {
                        await refuseOrder(order.orderId)
                        refreshOrders()
                      }}
                    >
                      拒绝
                    </button>
                  </>
                }
              />
            ))
          )}
        </div>
      )}
    </div>
  )
}
