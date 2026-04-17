import type { FileItem } from '@/types/file'
import type { PageRecord } from '@/types/page'
import type {
  ShareCreateParams,
  ShareCreateResponse,
  ShareItem,
  SharePageQuery,
  ShareThin,
  ShareValidParams,
  ShareAccessRecord,
} from '@/types/share'
import { request } from './request'

export function getMySharePage(params?: SharePageQuery) {
  return request.get<PageRecord<ShareItem>>('/api/v1/fs/share/pages', { params })
}

export function shareFiles(params: ShareCreateParams) {
  return request.post<ShareCreateResponse>('/api/v1/fs/share/create', params)
}

export function cancelShares(ids: string[]) {
  return request.delete('/api/v1/fs/share/cancels', { data: ids })
}

export function clearAllShares() {
  return request.delete('/api/v1/fs/share/clears')
}

export function getShareDetail(shareId: string) {
  return request.get<ShareThin>(`/api/v1/fs/share/${shareId}/info`)
}

export function validateShareCode(params: ShareValidParams) {
  return request.post<boolean>('/api/v1/fs/share/verify/code', params)
}

export function getShareItemList(shareId: string, parentId?: string) {
  return request.get<FileItem[]>(`/api/v1/fs/share/${shareId}/items`, {
    params: parentId ? { parentId } : undefined,
  })
}

export function getShareDetailById(shareId: string) {
  return request.get<ShareItem>(`/api/v1/fs/share/${shareId}`)
}

export function getShareAccessRecords(shareId: string) {
  return request.get<ShareAccessRecord[]>(`/api/v1/fs/share/${shareId}/access/records`)
}

export function downloadShareFile(shareId: string, fileId: string) {
  return request.get(`/api/v1/fs/share/${shareId}/download/${fileId}`, {
    responseType: 'blob',
  })
}
