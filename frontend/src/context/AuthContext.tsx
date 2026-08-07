import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { getProfile } from '../api/customer'
import type { UserProfile, UserRole } from '../types'

interface AuthContextValue {
  token: string | null
  profile: UserProfile | null
  loading: boolean
  isAuthenticated: boolean
  role: UserRole | null
  isCustomer: boolean
  isMerchant: boolean
  isRider: boolean
  login: (token: string) => Promise<void>
  logout: () => void
  refreshProfile: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

function parseRoleFromToken(token: string): UserRole | null {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    return (payload.role as UserRole) ?? null
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(!!localStorage.getItem('token'))

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    setToken(null)
    setProfile(null)
  }, [])

  const refreshProfile = useCallback(async () => {
    if (!localStorage.getItem('token')) return
    const data = await getProfile()
    setProfile(data)
  }, [])

  const login = useCallback(async (newToken: string) => {
    localStorage.setItem('token', newToken)
    setToken(newToken)
    const data = await getProfile()
    setProfile(data)
  }, [])

  useEffect(() => {
    const handler = () => logout()
    window.addEventListener('auth:logout', handler)
    return () => window.removeEventListener('auth:logout', handler)
  }, [logout])

  useEffect(() => {
    if (!token) {
      setLoading(false)
      return
    }
    setLoading(true)
    refreshProfile()
      .catch(() => logout())
      .finally(() => setLoading(false))
  }, [token, refreshProfile, logout])

  const role = profile?.userRole ?? (token ? parseRoleFromToken(token) : null)

  const value = useMemo<AuthContextValue>(
    () => ({
      token,
      profile,
      loading,
      isAuthenticated: !!token,
      role,
      isCustomer: role === 'customer',
      isMerchant: role === 'merchant',
      isRider: role === 'rider',
      login,
      logout,
      refreshProfile,
    }),
    [token, profile, loading, role, login, logout, refreshProfile],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
