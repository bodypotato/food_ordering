import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { searchGoods, searchStores } from '../api/customer'
import type { Goods, Store } from '../types'

type Tab = 'goods' | 'stores'

export function HomePage() {
  const [tab, setTab] = useState<Tab>('stores')
  const [keyword, setKeyword] = useState('')
  const [searchInput, setSearchInput] = useState('')
  const [stores, setStores] = useState<Store[]>([])
  const [goods, setGoods] = useState<Goods[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      setLoading(true)
      setError('')
      try {
        if (tab === 'stores') {
          const result = await searchStores(keyword)
          setStores(result.records)
        } else {
          const result = await searchGoods(keyword)
          setGoods(result.records)
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : '加载失败')
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [tab, keyword])

  function handleSearch(e: React.FormEvent) {
    e.preventDefault()
    setKeyword(searchInput.trim())
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1>发现美食</h1>
        <p className="page-desc">
          无论您是顾客、商家还是骑手，都可以在这里浏览店铺和商品、下单点餐。
        </p>
      </div>

      <form className="search-bar" onSubmit={handleSearch}>
        <input
          placeholder={tab === 'stores' ? '搜索店铺名称或地址...' : '搜索商品名称...'}
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
        />
        <button type="submit" className="btn-primary">
          搜索
        </button>
      </form>

      <div className="tabs">
        <button
          type="button"
          className={tab === 'stores' ? 'tab active' : 'tab'}
          onClick={() => setTab('stores')}
        >
          店铺
        </button>
        <button
          type="button"
          className={tab === 'goods' ? 'tab active' : 'tab'}
          onClick={() => setTab('goods')}
        >
          商品
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {loading && <div className="page-loading">加载中...</div>}

      {!loading && tab === 'stores' && (
        <div className="card-grid">
          {stores.length === 0 ? (
            <p className="empty">暂无店铺</p>
          ) : (
            stores.map((store) => (
              <Link key={store.storeId} to={`/stores/${store.storeId}`} className="store-card">
                <h3>{store.storeName}</h3>
                <p>{store.storeAddress}</p>
                <span className="card-link">进入店铺 →</span>
              </Link>
            ))
          )}
        </div>
      )}

      {!loading && tab === 'goods' && (
        <div className="card-grid">
          {goods.length === 0 ? (
            <p className="empty">暂无商品</p>
          ) : (
            goods.map((item) => (
              <div key={item.goodsId} className="goods-card">
                <h3>{item.goodsName}</h3>
                <p className="goods-store">{item.storeName}</p>
                <p className="goods-price">¥{Number(item.goodsPrice).toFixed(2)}</p>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  )
}
