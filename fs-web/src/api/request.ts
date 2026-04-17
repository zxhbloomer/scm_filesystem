import axios, {
  AxiosRequestConfig,
  AxiosResponse,
  InternalAxiosRequestConfig,
} from 'axios'
import { toast } from 'sonner'

export interface HttpResponse<T = unknown> {
  success: boolean
  message: string
  code: number
  data: T
}

let isShowingLogoutModal = false
let logoutDialogCallback: (() => void) | null = null

export const setLogoutCallback = (callback: () => void) => {
  logoutDialogCallback = callback
}

const service = axios.create({
  // 生产环境（集成到 Spring Boot）需要加 /fs context-path
  // 开发环境（npm run dev）Vite proxy 已处理，不需要前缀
  baseURL: import.meta.env.PROD ? '/fs' : '/',
  timeout: 30000,
  withCredentials: true,
})

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Session 模式：不需要手动附加 token，浏览器自动携带 FS_SESSION Cookie
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response: AxiosResponse<HttpResponse>) => {
    const { data: res, config } = response

    if (config.responseType === 'blob') {
      return response
    }

    // scm_filesystem 的 ApiJsonResultAo 用 success 字段判断
    if (res.success === true) {
      return response
    }

    const showError = (config as any).showErrorMessage !== false

    // HTTP 401/403 由 response error 拦截器处理
    if (showError) {
      toast.error(res.message || '操作失败')
    }

    const error: any = new Error(res.message || 'Error')
    error.code = res.code
    error.response = response
    return Promise.reject(error)
  },
  (error) => {
    const config = error.config || {}
    const showError = (config as any).showErrorMessage !== false

    if (error.response) {
      const { status } = error.response

      if ([401, 403].includes(status)) {
        // 在登录页收到 401 是正常的（初始化检查 Session），不弹 toast 不跳转
        if (window.location.pathname === import.meta.env.BASE_URL + 'login' ||
            window.location.pathname === '/login') {
          return Promise.reject(error)
        }
        // Session 过期或未登录
        if (!isShowingLogoutModal) {
          isShowingLogoutModal = true
          if (logoutDialogCallback) {
            logoutDialogCallback()
          } else {
            toast.error('登录已过期，请重新登录')
            setTimeout(() => {
              window.location.href = import.meta.env.BASE_URL + 'login'
              isShowingLogoutModal = false
            }, 1500)
          }
        }
        return Promise.reject(error)
      }

      if (showError && !error.isErrorShown) {
        let errorMessage = '操作失败'
        switch (status) {
          case 400:
            errorMessage = error.response.data?.message || '请求参数错误'
            break
          case 404:
            errorMessage = '请求的资源不存在'
            break
          case 500:
            errorMessage = error.response.data?.message || '服务器内部错误'
            break
          default:
            errorMessage = error.response.data?.message || `请求失败(${status})`
        }
        toast.error(errorMessage)
      }
    } else if (showError) {
      if (error.message?.includes('timeout')) {
        toast.error('请求超时，请检查网络连接')
      } else if (error.message?.includes('Network Error')) {
        toast.error('网络连接失败，请检查网络')
      }
    }

    return Promise.reject(error)
  }
)

export const request = {
  get<T = any>(url: string, config?: AxiosRequestConfig) {
    return service
      .get<T, AxiosResponse<HttpResponse<T>>>(url, config)
      .then((response) => response.data.data)
  },

  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig) {
    return service
      .post<T, AxiosResponse<HttpResponse<T>>>(url, data, config)
      .then((response) => response.data.data)
  },

  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig) {
    return service
      .put<T, AxiosResponse<HttpResponse<T>>>(url, data, config)
      .then((response) => response.data.data)
  },

  delete<T = any>(url: string, config?: AxiosRequestConfig) {
    return service
      .delete<T, AxiosResponse<HttpResponse<T>>>(url, config)
      .then((response) => response.data.data)
  },
}

export default service
