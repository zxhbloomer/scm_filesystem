import type {
  FileListParams,
  FileItem,
  FileRecycleItem,
  RecyclePageQuery,
} from '@/types/file'
import type { PageRecord } from '@/types/page'
import { request } from './request'

export function getFileList(params: FileListParams) {
  return request.get<PageRecord<FileItem>>('/api/v1/fs/file/list', { params })
}

export function getFileDetail(fileId: string) {
  return request.get<FileItem>(`/api/v1/fs/file/${fileId}`)
}

export function getFolders(parentId?: string | null) {
  return request.get<FileItem[]>('/api/v1/fs/file/dirs', {
    params: parentId ? { parentId } : {},
  })
}

export function getFolderPath(folderId: string) {
  return request.get<FileItem[]>(`/api/v1/fs/file/directory/${folderId}/path`)
}

export function createFolder(data: { folderName: string; parentId?: string }) {
  return request.post<FileItem>('/api/v1/fs/file/directory', data)
}

export function deleteFiles(fileIds: string[]) {
  return request.delete('/api/v1/fs/file', { data: fileIds })
}

export function renameFile(fileId: string, displayName: string) {
  return request.put(`/api/v1/fs/file/${fileId}/rename`, { displayName })
}

export function moveFiles(dirId: string, fileIds: string[]) {
  return request.put('/api/v1/fs/file/moves', { dirId, fileIds })
}

export function getRecyclePage(params?: RecyclePageQuery) {
  return request.get<PageRecord<FileRecycleItem>>('/api/v1/fs/file/recycle/pages', { params })
}

export function restoreFiles(fileIds: string[]) {
  return request.put('/api/v1/fs/file/recycles', fileIds)
}

export function permanentDeleteFiles(fileIds: string[]) {
  return request.delete('/api/v1/fs/file/recycles', { data: fileIds })
}

export function clearRecycle() {
  return request.delete('/api/v1/fs/file/recycles/clear')
}

export function favoriteFile(fileIds: string[]) {
  return request.post('/api/v1/fs/file/favorites', fileIds)
}

export function unfavoriteFile(fileIds: string[]) {
  return request.delete('/api/v1/fs/file/favorites', { data: fileIds })
}

export function getFilePreviewUrl(fileId: string, expireSeconds = 180) {
  return request.get<string>(`/api/v1/fs/file/url/${fileId}`, { params: { expireSeconds } })
}

export function getPreviewToken(fileId: string) {
  return request.post<string>(`/api/v1/fs/preview/token/${fileId}`)
}

export function downloadFile(fileId: string) {
  const base = `${import.meta.env.VITE_API_BASE_URL ?? ''}/fs`
  window.open(`${base}/api/v1/fs/file/download/${fileId}`, '_blank')
}
