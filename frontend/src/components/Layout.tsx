import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'

const ROLE_LABELS: Record<string, string> = {
  customer: '顾客',
  merchant: '商家',
  rider: '骑手',
}

export function Layout() {
  const { profile, logout, isMerchant, isRider } = useAuth()
  const { totalCount } = useCart()

  return (
    <div className="app-layout">
      <header className="app-header">
        <Link to="/" className="logo">
          美食订餐
        </Link>
        <nav className="main-nav">
          <NavLink to="/" end>
            首页
          </NavLink>
          <NavLink to="/orders">我的订单</NavLink>
          {isMerchant && <NavLink to="/merchant">商家中心</NavLink>}
          {isRider && <NavLink to="/rider">骑手中心</NavLink>}
          <NavLink to="/profile">个人中心</NavLink>
          {totalCount > 0 && (
            <NavLink to="/cart" className="cart-badge">
              购物车 ({totalCount})
            </NavLink>
          )}
        </nav>
        <div className="header-user">
          {profile && (
            <span className="user-badge">
              {profile.userName}
              <em>{ROLE_LABELS[profile.userRole] ?? profile.userRole}</em>
            </span>
          )}
          <button type="button" className="btn-text" onClick={logout}>
            退出
          </button>
        </div>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
    </div>
  )
}
