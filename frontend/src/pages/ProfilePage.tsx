import { type FormEvent, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { updateName, updatePassword } from '../api/customer'
import { logoutMerchant } from '../api/merchant'
import { becomeMerchant, becomeRider } from '../api/roles'
import { useAuth } from '../context/AuthContext'

const ROLE_LABELS: Record<string, string> = {
  customer: '顾客',
  merchant: '商家',
  rider: '骑手',
}

export function ProfilePage() {
  const navigate = useNavigate()
  const { profile, isCustomer, isMerchant, refreshProfile, logout } = useAuth()
  const [newName, setNewName] = useState('')
  const [passwords, setPasswords] = useState({ oldPassword: '', newPassword: '' })
  const [merchantForm, setMerchantForm] = useState({ storeName: '', storeAddress: '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  if (!profile) return <div className="page-loading">加载中...</div>

  async function handleUpdateName(e: FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await updateName(newName)
      await refreshProfile()
      setMessage('昵称已更新')
      setNewName('')
    } catch (err) {
      setError(err instanceof Error ? err.message : '更新失败')
    }
  }

  async function handleUpdatePassword(e: FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await updatePassword(passwords.oldPassword, passwords.newPassword)
      setMessage('密码已更新')
      setPasswords({ oldPassword: '', newPassword: '' })
    } catch (err) {
      setError(err instanceof Error ? err.message : '更新失败')
    }
  }

  async function handleBecomeMerchant(e: FormEvent) {
    e.preventDefault()
    if (!window.confirm('成为商家后身份将切换为商家，每人只能拥有一个身份。升级后需重新登录，确定继续？')) {
      return
    }
    setError('')
    try {
      await becomeMerchant(merchantForm.storeName, merchantForm.storeAddress)
      alert('已成为商家，请重新登录以获取新身份权限')
      logout()
      navigate('/login')
    } catch (err) {
      setError(err instanceof Error ? err.message : '升级失败')
    }
  }

  async function handleBecomeRider() {
    if (!window.confirm('成为骑手后身份将切换为骑手，每人只能拥有一个身份。升级后需重新登录，确定继续？')) {
      return
    }
    setError('')
    try {
      await becomeRider()
      alert('已成为骑手，请重新登录以获取新身份权限')
      logout()
      navigate('/login')
    } catch (err) {
      setError(err instanceof Error ? err.message : '升级失败')
    }
  }

  async function handleMerchantLogout() {
    const password = window.prompt('请输入密码以退出商家身份（将删除所有店铺和商品）')
    if (!password) return
    try {
      await logoutMerchant(password)
      alert('已恢复为顾客身份，请重新登录')
      logout()
      navigate('/login')
    } catch (err) {
      alert(err instanceof Error ? err.message : '操作失败')
    }
  }

  return (
    <div className="page">
      <h1>个人中心</h1>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <section className="profile-card">
        <h2>基本信息</h2>
        <dl className="info-list">
          <div>
            <dt>用户名</dt>
            <dd>{profile.userName}</dd>
          </div>
          <div>
            <dt>邮箱</dt>
            <dd>{profile.userEmail}</dd>
          </div>
          <div>
            <dt>当前身份</dt>
            <dd>
              <span className={`role-tag role-${profile.userRole}`}>
                {ROLE_LABELS[profile.userRole] ?? profile.userRole}
              </span>
            </dd>
          </div>
          <div>
            <dt>余额</dt>
            <dd>¥{Number(profile.userBalance).toFixed(2)}</dd>
          </div>
          <div>
            <dt>手机</dt>
            <dd>{profile.userPhone || '-'}</dd>
          </div>
        </dl>
      </section>

      <section className="profile-card">
        <h2>修改昵称</h2>
        <form onSubmit={handleUpdateName} className="inline-form">
          <input
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="新昵称"
            required
            maxLength={20}
          />
          <button type="submit" className="btn-secondary">
            保存
          </button>
        </form>
      </section>

      <section className="profile-card">
        <h2>修改密码</h2>
        <form onSubmit={handleUpdatePassword} className="stack-form">
          <input
            type="password"
            placeholder="原密码"
            value={passwords.oldPassword}
            onChange={(e) => setPasswords({ ...passwords, oldPassword: e.target.value })}
            required
          />
          <input
            type="password"
            placeholder="新密码"
            value={passwords.newPassword}
            onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })}
            required
            minLength={6}
          />
          <button type="submit" className="btn-secondary">
            更新密码
          </button>
        </form>
      </section>

      {isCustomer && (
        <section className="profile-card highlight">
          <h2>身份升级</h2>
          <p className="hint">
            仅<strong>顾客</strong>身份可以升级为商家或骑手。每人只能拥有一个身份，升级后仍可使用顾客功能（点餐、搜索等）。
          </p>

          <div className="upgrade-grid">
            <div className="upgrade-box">
              <h3>成为商家</h3>
              <form onSubmit={handleBecomeMerchant} className="stack-form">
                <input
                  placeholder="店铺名称"
                  value={merchantForm.storeName}
                  onChange={(e) => setMerchantForm({ ...merchantForm, storeName: e.target.value })}
                  required
                />
                <input
                  placeholder="店铺地址"
                  value={merchantForm.storeAddress}
                  onChange={(e) => setMerchantForm({ ...merchantForm, storeAddress: e.target.value })}
                  required
                />
                <button type="submit" className="btn-primary">
                  申请成为商家
                </button>
              </form>
            </div>

            <div className="upgrade-box">
              <h3>成为骑手</h3>
              <p>注册为平台骑手，接单配送赚取配送费。</p>
              <button type="button" className="btn-primary" onClick={handleBecomeRider}>
                申请成为骑手
              </button>
            </div>
          </div>
        </section>
      )}

      {isMerchant && (
        <section className="profile-card">
          <h2>商家身份管理</h2>
          <p className="hint">
            您当前是商家身份，可在 <Link to="/merchant">商家中心</Link> 管理店铺和订单。
            退出商家身份将删除所有店铺和商品，恢复为顾客。
          </p>
          <button type="button" className="btn-danger" onClick={handleMerchantLogout}>
            退出商家身份
          </button>
        </section>
      )}

      {!isCustomer && !isMerchant && profile.userRole === 'rider' && (
        <section className="profile-card">
          <h2>骑手身份</h2>
          <p className="hint">
            您当前是骑手身份，可在 <Link to="/rider">骑手中心</Link> 接单配送。
            同时您仍可使用首页点餐、查看订单等顾客功能。
          </p>
        </section>
      )}
    </div>
  )
}
