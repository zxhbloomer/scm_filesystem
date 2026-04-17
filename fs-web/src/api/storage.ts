import type { StoragePlatform, StorageSetting, ActiveStoragePlatform, AddStorageSettingParams, UpdateStorageSettingParams } from '@/types/storage'
import { request } from './request'

export function getStoragePlatforms() {
  return request.get<StoragePlatform[]>('/api/v1/fs/storage/platforms')
}

export function getUserStorageSettings() {
  return request.get<StorageSetting[]>('/api/v1/fs/storage/platform/settings')
}

export function addStorageSetting(data: AddStorageSettingParams) {
  return request.post('/api/v1/fs/storage/settings', data)
}

export function updateStorageSetting(data: UpdateStorageSettingParams) {
  return request.put('/api/v1/fs/storage/settings', data)
}

export function deleteStorageSetting(id: number) {
  return request.delete(`/api/v1/fs/storage/settings/${id}`)
}

export function toggleStorageSetting(id: string, action: number) {
  return request.post(`/api/v1/fs/storage/settings/${id}/${action}`)
}

export function getStoragePlatformsSettings(identifier: string) {
  return request.get<StorageSetting>(`/api/v1/fs/storage/platform/${identifier}`)
}

export function getActiveStoragePlatforms() {
  return request.get<ActiveStoragePlatform[]>('/api/v1/fs/storage/active-platforms')
}
