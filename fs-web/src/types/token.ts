/**
 * 令牌关联存储配置项
 */
export interface TokenStorageItem {
  setting_id: string
  weight: number
  setting_enabled?: boolean
  platform_name?: string
  platform_identifier?: string
}

/**
 * 令牌类型定义
 */
export interface Token {
  id: string
  name: string
  /** 脱敏格式: sk-xxxxxxxx****xxxx，仅创建和重置时返回明文 */
  secret_key: string
  strategy: 'weight' | 'failover'
  owner_user_id: string
  expire_time?: string
  allow_ips?: string
  quota: number
  used_quota: number
  status: number
  remark?: string
  /** 列表查询可能不含此字段，详情查询才包含 */
  storages?: TokenStorageItem[]
  c_time?: string
  u_time?: string
}

/**
 * 令牌分页查询参数
 */
export interface TokenPageParams {
  name?: string
  status?: number
  pageCondition: {
    current: number
    size: number
  }
}

/**
 * 创建令牌参数
 */
export interface CreateTokenParams {
  name: string
  strategy: 'weight' | 'failover'
  expire_time?: string
  allow_ips?: string
  quota?: number
  remark?: string
  storages?: TokenStorageItem[]
}

/**
 * 更新令牌参数
 */
export interface UpdateTokenParams {
  id: string
  name: string
  strategy: 'weight' | 'failover'
  expire_time?: string
  allow_ips?: string
  quota?: number
  remark?: string
  storages?: TokenStorageItem[]
}

/**
 * 分页结果
 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
