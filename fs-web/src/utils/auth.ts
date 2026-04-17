// Session-based 认证：认证状态由服务端 Session + Cookie 维护
// 前端不存储 token，通过调用用户信息接口判断是否已登录

export const getToken = (): string | null => {
  // Session 模式下无 token，返回占位符供兼容旧代码
  return sessionStorage.getItem('_session_active')
}

export const setToken = (_token: string, _remember: boolean = false): void => {
  // Session 模式：登录成功后标记 session 活跃状态
  sessionStorage.setItem('_session_active', '1')
}

export const clearToken = (): void => {
  sessionStorage.removeItem('_session_active')
}

export const isLogin = (): boolean => {
  return !!getToken()
}
