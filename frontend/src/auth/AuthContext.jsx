import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi, setUnauthorizedHandler, tokenStore } from '../api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(!!tokenStore.get())

  const logout = useCallback(() => {
    tokenStore.clear()
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(logout)
    if (tokenStore.get()) {
      authApi.me().then(setUser).catch(logout).finally(() => setLoading(false))
    }
  }, [logout])

  const value = useMemo(() => {
    const roles = user?.roles?.map((r) => r.name) || []
    const perms = user?.permissions || []
    const startSession = (res) => {
      tokenStore.set(res.token)
      setUser(res.user)
    }
    return {
      user,
      loading,
      logout,
      login: (username, password) => authApi.login(username, password).then(startSession),
      register: (data) => authApi.register(data).then(startSession),
      refresh: () => authApi.me().then(setUser),
      hasRole: (...r) => r.some((x) => roles.includes(x)),
      can: (p) => perms.includes(p),
    }
  }, [user, loading, logout])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
