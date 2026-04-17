import type { Token, TokenPageParams, CreateTokenParams, UpdateTokenParams, PageResult } from '@/types/token'
import { request } from './request'

export function getTokenPage(params: TokenPageParams) {
  // Spring @ModelAttribute 只识别点号格式 pageCondition.current，不识别方括号格式
  // 将嵌套对象展平为独立参数传递
  const flatParams: Record<string, any> = {}
  if (params.name) flatParams.name = params.name
  if (params.status !== undefined) flatParams.status = params.status
  flatParams['pageCondition.current'] = params.pageCondition.current
  flatParams['pageCondition.size'] = params.pageCondition.size
  return request.get<PageResult<Token>>('/api/v1/fs/token/list', { params: flatParams })
}

export function getTokenDetail(id: string) {
  return request.get<Token>(`/api/v1/fs/token/${id}`)
}

export function createToken(data: CreateTokenParams) {
  return request.post<Token>('/api/v1/fs/token', data)
}

export function updateToken(data: UpdateTokenParams) {
  return request.put<number>('/api/v1/fs/token', data)
}

export function deleteToken(id: string) {
  return request.delete<number>(`/api/v1/fs/token/${id}`)
}

export function resetTokenSecretKey(id: string) {
  return request.post<string>(`/api/v1/fs/token/${id}/reset`)
}

export function toggleTokenStatus(id: string, status: number) {
  return request.post<number>(`/api/v1/fs/token/${id}/toggle`, null, { params: { status } })
}
