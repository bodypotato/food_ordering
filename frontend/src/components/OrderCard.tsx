import type { Order } from '../types'
import { getOrderStatusLabel } from '../utils/orderStatus'

interface OrderCardProps {
  order: Order
  actions?: React.ReactNode
}

export function OrderCard({ order, actions }: OrderCardProps) {
  return (
    <article className="order-card">
      <div className="order-card-header">
        <span>订单 #{order.orderId}</span>
        <span className={`status status-${order.status}`}>
          {getOrderStatusLabel(order.status)}
        </span>
      </div>
      <ul className="order-items">
        {order.goodsMsg.map((item, idx) => (
          <li key={idx}>
            {item.goodsName} × {item.goodsQuantity}
            <span>¥{Number(item.goodsPrice).toFixed(2)}</span>
          </li>
        ))}
      </ul>
      <div className="order-meta">
        <p>店铺：{order.goodsMsg[0]?.storeName ?? '-'}</p>
        <p>配送地址：{order.deliverAddress}</p>
        {order.riderMsg && (
          <p>骑手：{order.riderMsg.riderName} (#{order.riderMsg.riderId})</p>
        )}
        <p>下单时间：{new Date(order.createTime).toLocaleString()}</p>
      </div>
      <div className="order-footer">
        <div className="order-price">
          <span>商品 ¥{Number(order.orderSumPrice).toFixed(2)}</span>
          <span>配送费 ¥{Number(order.riderServiceFee).toFixed(2)}</span>
          <strong>
            合计 ¥{(Number(order.orderSumPrice) + Number(order.riderServiceFee)).toFixed(2)}
          </strong>
        </div>
        {actions && <div className="order-actions">{actions}</div>}
      </div>
    </article>
  )
}
