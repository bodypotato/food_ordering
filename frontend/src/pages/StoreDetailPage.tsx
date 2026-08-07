import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getStoreGoods } from '../api/customer'
import { useCart } from '../context/CartContext'
import type { Goods } from '../types'

export function StoreDetailPage() {
  const { storeId } = useParams<{ storeId: string }>()
  const { addItem, totalCount } = useCart()
  const [goods, setGoods] = useState<Goods[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!storeId) return
    setLoading(true)
    getStoreGoods(Number(storeId))
      .then(setGoods)
      .catch((err) => setError(err instanceof Error ? err.message : '加载失败'))
      .finally(() => setLoading(false))
  }, [storeId])

  function handleAdd(item: Goods) {
    addItem({
      goodsId: item.goodsId,
      goodsName: item.goodsName,
      goodsPrice: Number(item.goodsPrice),
      storeId: Number(storeId),
      storeName: item.storeName,
    })
  }

  if (loading) return <div className="page-loading">加载中...</div>
  if (error) return <div className="alert alert-error">{error}</div>

  const storeName = goods[0]?.storeName ?? '店铺'

  return (
    <div className="page">
      <div className="page-header row">
        <div>
          <Link to="/" className="back-link">
            ← 返回首页
          </Link>
          <h1>{storeName}</h1>
        </div>
        {totalCount > 0 && (
          <Link to="/cart" className="btn-primary">
            去结算 ({totalCount})
          </Link>
        )}
      </div>

      <div className="card-grid">
        {goods.length === 0 ? (
          <p className="empty">该店铺暂无商品</p>
        ) : (
          goods.map((item) => (
            <div key={item.goodsId} className="goods-card">
              <h3>{item.goodsName}</h3>
              <p className="goods-price">¥{Number(item.goodsPrice).toFixed(2)}</p>
              <button type="button" className="btn-secondary" onClick={() => handleAdd(item)}>
                加入购物车
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  )
}
