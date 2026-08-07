import { type FormEvent, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { login as loginApi } from '../api/auth'
import { useAuth } from '../context/AuthContext'

export function LoginPage() {
  const navigate = useNavigate()
  const { login, isAuthenticated } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  if (isAuthenticated) {
    return <Navigate to="/" replace />
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      const token = await loginApi(email, password)
      await login(token)
      navigate('/')
    } catch (err) {
      const msg = err instanceof Error ? err.message : '登录失败'
      setError(msg || '登录失败，请检查账号密码或后端连接')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-page">
      <form className="auth-card" onSubmit={handleSubmit}>
        <h1>登录</h1>
        <p className="auth-subtitle">登录后即可点餐、管理订单</p>
        {error && <div className="alert alert-error">{error}</div>}
        <label>
          邮箱
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            autoComplete="email"
          />
        </label>
        <label>
          密码
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            autoComplete="current-password"
          />
        </label>
        <button type="submit" className="btn-primary" disabled={submitting}>
          {submitting ? '登录中...' : '登录'}
        </button>
        <p className="auth-footer">
          还没有账号？<Link to="/register">立即注册</Link>
        </p>
      </form>
    </div>
  )
}
