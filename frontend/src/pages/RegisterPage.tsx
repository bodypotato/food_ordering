import { type FormEvent, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/auth'

export function RegisterPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({
    userName: '',
    userEmail: '',
    userPassword: '',
    userPhone: '',
  })
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await register({
        ...form,
        userPhone: form.userPhone || undefined,
      })
      navigate('/login', { state: { message: '注册成功，请登录' } })
    } catch (err) {
      setError(err instanceof Error ? err.message : '注册失败')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-page">
      <form className="auth-card" onSubmit={handleSubmit}>
        <h1>注册</h1>
        <p className="auth-subtitle">注册后默认为顾客身份，可升级为商家或骑手</p>
        {error && <div className="alert alert-error">{error}</div>}
        <label>
          用户名
          <input
            value={form.userName}
            onChange={(e) => setForm({ ...form, userName: e.target.value })}
            required
            maxLength={20}
          />
        </label>
        <label>
          邮箱
          <input
            type="email"
            value={form.userEmail}
            onChange={(e) => setForm({ ...form, userEmail: e.target.value })}
            required
          />
        </label>
        <label>
          密码
          <input
            type="password"
            value={form.userPassword}
            onChange={(e) => setForm({ ...form, userPassword: e.target.value })}
            required
            minLength={6}
            maxLength={20}
          />
        </label>
        <label>
          手机号（选填）
          <input
            value={form.userPhone}
            onChange={(e) => setForm({ ...form, userPhone: e.target.value })}
          />
        </label>
        <button type="submit" className="btn-primary" disabled={submitting}>
          {submitting ? '注册中...' : '注册'}
        </button>
        <p className="auth-footer">
          已有账号？<Link to="/login">去登录</Link>
        </p>
      </form>
    </div>
  )
}
