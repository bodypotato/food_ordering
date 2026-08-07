import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import type { UserRole } from '../types'

interface RoleRouteProps {
  role: UserRole
  children: React.ReactNode
}

const ROLE_LABELS: Record<string, string> = {
  merchant: '商家',
  rider: '骑手',
}

export function RoleRoute({ role, children }: RoleRouteProps) {
  const { profile, loading } = useAuth()

  if (loading) {
    return <div className="page-loading">加载中...</div>
  }

  if (profile?.userRole !== role) {
    return (
      <div className="page">
        <div className="alert alert-error">
          当前身份为「{profile?.userRole ?? '未知'}」，无法访问{ROLE_LABELS[role] ?? role}中心。
          每人只能拥有一个身份。
        </div>
        <Navigate to="/profile" replace />
      </div>
    )
  }

  return <>{children}</>
}
