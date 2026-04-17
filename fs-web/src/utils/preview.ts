import { toast } from 'sonner'
import { getPreviewToken } from '@/api/file'

/** 直接浏览器请求的 base（不走 axios/Vite proxy） */
const directBase = `${import.meta.env.VITE_API_BASE_URL ?? ''}/fs`

/**
 * 通过短时预览令牌打开文件预览页
 */
export async function openFilePreviewWithToken(
  fileId: string,
  _previewBaseUrl?: string
) {
  const previewWindow = window.open('', '_blank')

  if (!previewWindow) {
    toast.error('浏览器阻止了弹窗，请允许后重试')
    return
  }

  try {
    const token = await getPreviewToken(fileId)
    const previewUrl = `${directBase}/api/v1/fs/preview/${fileId}?previewToken=${encodeURIComponent(token)}`
    previewWindow.location.href = previewUrl
  } catch (error) {
    previewWindow.close()
    toast.error('获取预览凭证失败，请稍后重试')
  }
}
