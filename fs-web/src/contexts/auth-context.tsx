import {
  createContext,
  useContext,
  useState,
  useEffect,
  ReactNode,
} from 'react'
import type { UserInfo } from '@/types/user'
import { userApi } from '@/api'
import { setToken, clearToken } from '@/utils/auth'

interface AuthContextType {
  isAuthenticated: boolean
  user: UserInfo | null
  login: (userInfo: UserInfo) => Promise<void>
  logout: () => void
  updateUser: (userInfo: UserInfo) => void
  isLoading: boolean
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

interface AuthProviderProps {
  children: ReactNode
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [isAuthenticated, setIsAuthenticated] = useState(false)
  const [user, setUser] = useState<UserInfo | null>(null)
  const [isLoading, setIsLoading] = useState(true)

  // 初始化：通过调用用户信息接口判断 Session 是否有效
  useEffect(() => {
    const initAuth = async () => {
      try {
        const userInfo = await userApi.getUserInfo()
        if (userInfo) {
          setUser(userInfo)
          setIsAuthenticated(true)
          setToken('1') // 标记 session 活跃
        }
      } catch {
        // 401/403 说明未登录，正常情况
        clearToken()
      } finally {
        setIsLoading(false)
      }
    }
    initAuth()
  }, [])

  const login = async (userInfo: UserInfo) => {
    setToken('1')
    setUser(userInfo)
    setIsAuthenticated(true)

    // 同步到 Zustand store
    try {
      const { useUserStore } = await import('@/store/user')
      const userStore = useUserStore.getState()
      userStore.setUserInfo(userInfo)
      await userStore.loadTransferSetting()
    } catch (error) {
      console.error('同步用户信息到 store 失败:', error)
    }
  }

  const logout = async () => {
    try {
      await userApi.logout()
    } catch {
      // 忽略登出接口错误
    } finally {
      clearToken()
      setUser(null)
      setIsAuthenticated(false)

      // 清除 Zustand store
      import('@/store/user').then(({ useUserStore }) => {
        useUserStore.getState().clearUserInfo()
      })

      window.location.href = import.meta.env.BASE_URL + 'login'
    }
  }

  const updateUser = (userInfo: UserInfo) => {
    setUser(userInfo)
    import('@/store/user').then(({ useUserStore }) => {
      useUserStore.getState().setUserInfo(userInfo)
    })
  }

  const value: AuthContextType = {
    isAuthenticated,
    user,
    login,
    logout,
    updateUser,
    isLoading,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
