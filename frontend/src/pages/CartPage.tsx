import { type FormEvent, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { placeOrder } from '../api/customer'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'

export function CartPage() {
  const navigate = useNavigate()
  const { profile } = useAuth()
  const { items, storeId, storeName, totalAmount, totalCount, updateQuantity, removeItem, clearCart } =
    useCart()
  const [address, setAddress] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const riderFee = totalAmount / 10
  const grandTotal = totalAmount + riderFee

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (!storeId || items.length === 0) return
    setError('')
    setSubmitting(true)
    try {
      await placeOrder({
        deliverAddress: address,
        storeId,
        goodsMsg: items.map((i) => ({
          goodsId: i.goodsId,
          goodsQuantity: i.goodsQuantity,
        })),
      })
      clearCart()
      navigate('/orders', { state: { message: '下单成功，请前往订单页付款' } })
    } catch (err) {
      setError(err instanceof Error ? err.message : '下单失败')
    } finally {
      setSubmitting(false)
    }
  }

  if (items.length === 0) {
    return (
      <div className="page">
        <h1>购物车</h1>
        <p className="empty">购物车是空的</p>
        <Link to="/" className="btn-primary">
          去逛逛
        </Link>
      </div>
    )
  }

  return (
    <div className="page">
      <h1>购物车</h1>
      <p className="page-desc">店铺：{storeName}</p>

      <ul className="cart-list">
        {items.map((item) => (
          <li key={item.goodsId} className="cart-item">
            <div>
              <strong>{item.goodsName}</strong>
              <span>¥{item.goodsPrice.toFixed(2)}</span>
            </div>
            <div className="cart-item-actions">
              <button type="button" onClick={() => updateQuantity(item.goodsId, item.goodsQuantity - 1)}>
                -
              </button>
              <span>{item.goodsQuantity}</span>
              <button type="button" onClick={() => updateQuantity(item.goodsId, item.goodsQuantity + 1)}>
                +
              </button>
              <button type="button" className="btn-text danger" onClick={() => removeItem(item.goodsId)}>
                删除
              </button>
            </div>
          </li>
        ))}
      </ul>

      <div className="cart-summary">
        <p>商品小计：¥{totalAmount.toFixed(2)}（{totalCount} 件）</p>
        <p>预估配送费：¥{riderFee.toFixed(2)}</p>
        <p>
          <strong>预估合计：¥{grandTotal.toFixed(2)}</strong>
        </p>
        {profile && <p>账户余额：¥{Number(profile.userBalance).toFixed(2)}</p>}
      </div>

      <form className="checkout-form" onSubmit={handleSubmit}>
        {error && <div className="alert alert-error">{error}</div>}
        <label>
          配送地址
          <input
            value={address}
            onChange={(e) => setAddress(e.target.value)}
            required
            placeholder="请输入详细配送地址"
          />
        </label>
        <button type="submit" className="btn-primary" disabled={submitting}>
          {submitting ? '提交中...' : '提交订单'}
        </button>
      </form>
    </div>
  )
}
