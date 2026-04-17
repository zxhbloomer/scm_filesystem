import type {
  FileTransferTaskVO,
  InitUploadCmd,
  CheckUploadCmd,
  CheckUploadResultVO,
} from '@/types/transfer'
import { request } from './request'

export function initUpload(params: InitUploadCmd) {
  return request.post<string>('/api/v1/fs/transfer/init', params)
}

export function checkUpload(params: CheckUploadCmd) {
  return request.post<CheckUploadResultVO>('/api/v1/fs/transfer/check', params)
}

export function uploadChunk(
  file: Blob,
  taskId: string,
  chunkIndex: number,
  chunkMd5: string
) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('taskId', taskId)
  formData.append('chunkIndex', chunkIndex.toString())
  formData.append('chunkMd5', chunkMd5)
  return request.post('/api/v1/fs/transfer/chunk', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000,
  })
}

export function getUploadedChunks(taskId: string) {
  return request.get<number[]>(`/api/v1/fs/transfer/chunks/${taskId}`)
}

export function mergeChunks(taskId: string) {
  return request.post<string>(`/api/v1/fs/transfer/merge/${taskId}`)
}

export function cancelUpload(taskId: string) {
  return request.delete(`/api/v1/fs/transfer/cancel/${taskId}`)
}

export function getTransferFiles() {
  return request.get<FileTransferTaskVO[]>('/api/v1/fs/transfer/files')
}

export function pauseUpload(taskId: string) {
  return request.post(`/api/v1/fs/transfer/pause/${taskId}`)
}

export function resumeUpload(taskId: string) {
  return request.post(`/api/v1/fs/transfer/resume/${taskId}`)
}

export function clearCompletedTasks() {
  return request.delete('/api/v1/fs/transfer/clears')
}
