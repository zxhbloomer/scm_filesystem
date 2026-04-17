import {
  TransferSetting,
  UpdateTransferSettingCmd,
} from '@/types/transfer-setting'
import { UserInfo } from '@/types/user'
import { request } from './request'
import axios from 'axios'

// context-path 前缀：生产环境集成到 Spring Boot 时需要 /fs，开发时 Vite proxy 已处理
const CTX = import.meta.env.PROD ? '/fs' : ''

export const userApi = {
  // 登录：Spring Security form login，必须用 form-data 格式
  login: (data: { username: string; password: string }) => {
    const formData = new URLSearchParams()
    formData.append('username', data.username)
    formData.append('password', data.password)
    return axios.post(`${CTX}/api/v1/user/token/get`, formData, {
      withCredentials: true,
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    })
  },

  // 获取当前登录用户信息
  getUserInfo: () => {
    return request.get<UserInfo>('/api/v1/fs/user/info')
  },

  // 更新用户信息
  updateUserInfo: (data: Partial<UserInfo>) => {
    return request.put<UserInfo>('/api/v1/fs/user/info', data)
  },

  // 修改密码
  changePassword: (data: { oldPassword: string; newPassword: string }) => {
    return request.put('/api/v1/fs/user/password', data)
  },

  // 退出登录
  logout: () => {
    return axios.post(`${CTX}/api/v1/logout`, null, { withCredentials: true })
  },

  // 获取传输设置
  getTransferSetting: () => {
    return request.get<TransferSetting>('/api/v1/fs/user/transfer/setting')
  },

  // 更新传输设置
  updateTransferSetting: (data: UpdateTransferSettingCmd) => {
    return request.put<TransferSetting>('/api/v1/fs/user/transfer/setting', data)
  },
}
