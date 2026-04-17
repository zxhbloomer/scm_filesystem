import { useState, useEffect } from 'react'
import { useQuery } from '@tanstack/react-query'
import type { Token, UpdateTokenParams, TokenStorageItem } from '@/types/token'
import { Plus, Trash2, AlertCircle } from 'lucide-react'
import { toast } from 'sonner'
import { updateToken, getTokenDetail } from '@/api/token'
import { getUserStorageSettings } from '@/api/storage'
import { Button } from '@/components/ui/button'
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import { Separator } from '@/components/ui/separator'

interface EditTokenDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  token: Token | null
  onSuccess: () => void
}

export function EditTokenDialog({ open, onOpenChange, token, onSuccess }: EditTokenDialogProps) {
  const [form, setForm] = useState<UpdateTokenParams | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [errors, setErrors] = useState<Record<string, string>>({})

  const { data: storageSettings = [] } = useQuery({
    queryKey: ['userStorageSettings'],
    queryFn: getUserStorageSettings,
    enabled: open,
  })

  // 加载令牌详情（含 storages）
  const { data: tokenDetail } = useQuery({
    queryKey: ['tokenDetail', token?.id],
    queryFn: () => getTokenDetail(token!.id),
    enabled: open && !!token?.id,
    staleTime: 0,
  })

  useEffect(() => {
    if (!open) {
      setForm(null)
      setErrors({})
      return
    }
    if (tokenDetail) {
      setForm({
        id: tokenDetail.id,
        name: tokenDetail.name,
        strategy: tokenDetail.strategy,
        expire_time: tokenDetail.expire_time ?? '',
        allow_ips: tokenDetail.allow_ips ?? '',
        quota: tokenDetail.quota,
        remark: tokenDetail.remark ?? '',
        storages: (tokenDetail.storages ?? []).map(s => ({
          setting_id: s.setting_id,
          weight: s.weight,
        })),
      })
    }
  }, [open, tokenDetail])

  const validate = (): boolean => {
    if (!form) return false
    const newErrors: Record<string, string> = {}
    if (!form.name.trim()) newErrors.name = '请输入令牌名称'
    if ((form.storages ?? []).length === 0) newErrors.storages = '请至少添加一个存储配置'
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleAddStorage = () => {
    if (!form) return
    setForm(prev => prev ? ({
      ...prev,
      storages: [...(prev.storages ?? []), { setting_id: '', weight: 1 }],
    }) : prev)
  }

  const handleRemoveStorage = (index: number) => {
    if (!form) return
    setForm(prev => prev ? ({
      ...prev,
      storages: (prev.storages ?? []).filter((_, i) => i !== index),
    }) : prev)
  }

  const handleStorageChange = (index: number, field: keyof TokenStorageItem, value: string | number) => {
    if (!form) return
    setForm(prev => {
      if (!prev) return prev
      const storages = [...(prev.storages ?? [])]
      storages[index] = { ...storages[index], [field]: value }
      return { ...prev, storages }
    })
    if (errors.storages) setErrors(prev => ({ ...prev, storages: '' }))
  }

  const handleSubmit = async () => {
    if (!form || !validate()) return
    setIsSubmitting(true)
    try {
      const payload: UpdateTokenParams = {
        ...form,
        expire_time: form.expire_time || undefined,
        allow_ips: form.allow_ips || undefined,
        remark: form.remark || undefined,
      }
      await updateToken(payload)
      toast.success(`令牌 "${form.name}" 已更新`)
      onSuccess()
      onOpenChange(false)
    } finally {
      setIsSubmitting(false)
    }
  }

  const enabledStorages = storageSettings.filter(s => s.enabled)

  if (!form) {
    return (
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className='max-w-2xl'>
          <DialogHeader><DialogTitle>编辑令牌</DialogTitle></DialogHeader>
          <div className='flex h-32 items-center justify-center'>
            <p className='text-muted-foreground'>加载中...</p>
          </div>
        </DialogContent>
      </Dialog>
    )
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className='max-h-[85vh] max-w-2xl overflow-y-auto'>
        <DialogHeader>
          <DialogTitle>编辑令牌</DialogTitle>
        </DialogHeader>

        <div className='space-y-4 px-1 pb-2'>
          <div className='space-y-2'>
            <Label htmlFor='edit-name'>
              令牌名称 <span className='text-red-500'>*</span>
            </Label>
            <Input
              id='edit-name'
              value={form.name}
              onChange={e => {
                setForm(prev => prev ? ({ ...prev, name: e.target.value }) : prev)
                if (errors.name) setErrors(prev => ({ ...prev, name: '' }))
              }}
              className={errors.name ? 'border-red-500' : ''}
            />
            {errors.name && (
              <div className='flex items-center gap-1 text-sm text-red-500'>
                <AlertCircle className='h-3 w-3' />
                <span>{errors.name}</span>
              </div>
            )}
          </div>

          <div className='grid grid-cols-2 gap-4'>
            <div className='space-y-2'>
              <Label>分配策略</Label>
              <Select
                value={form.strategy}
                onValueChange={v => setForm(prev => prev ? ({ ...prev, strategy: v as 'weight' | 'failover' }) : prev)}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value='weight'>权重随机</SelectItem>
                  <SelectItem value='failover'>故障转移</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className='space-y-2'>
              <Label htmlFor='edit-quota'>调用次数限制（0=无限制）</Label>
              <Input
                id='edit-quota'
                type='number'
                min={0}
                value={form.quota ?? 0}
                onChange={e => setForm(prev => prev ? ({ ...prev, quota: parseInt(e.target.value) || 0 }) : prev)}
              />
            </div>
          </div>

          <div className='space-y-2'>
            <Label htmlFor='edit-expire'>过期时间（留空=永不过期）</Label>
            <Input
              id='edit-expire'
              type='datetime-local'
              value={form.expire_time ?? ''}
              onChange={e => setForm(prev => prev ? ({ ...prev, expire_time: e.target.value }) : prev)}
            />
          </div>

          <div className='space-y-2'>
            <Label htmlFor='edit-ips'>IP 白名单（每行一个，留空=不限制）</Label>
            <Textarea
              id='edit-ips'
              value={form.allow_ips ?? ''}
              onChange={e => setForm(prev => prev ? ({ ...prev, allow_ips: e.target.value }) : prev)}
              rows={3}
            />
          </div>

          <div className='space-y-2'>
            <Label htmlFor='edit-remark'>备注</Label>
            <Input
              id='edit-remark'
              value={form.remark ?? ''}
              onChange={e => setForm(prev => prev ? ({ ...prev, remark: e.target.value }) : prev)}
            />
          </div>

          <Separator />

          <div className='space-y-3'>
            <div className='flex items-center justify-between'>
              <Label>
                关联存储配置 <span className='text-red-500'>*</span>
              </Label>
              <Button type='button' variant='outline' size='sm' onClick={handleAddStorage}>
                <Plus className='mr-1 h-3 w-3' />
                添加
              </Button>
            </div>

            {errors.storages && (
              <div className='flex items-center gap-1 text-sm text-red-500'>
                <AlertCircle className='h-3 w-3' />
                <span>{errors.storages}</span>
              </div>
            )}

            {(form.storages ?? []).map((item, index) => (
              <div key={index} className='flex items-center gap-2'>
                <Select
                  value={item.setting_id}
                  onValueChange={v => handleStorageChange(index, 'setting_id', v)}
                >
                  <SelectTrigger className='flex-1'>
                    <SelectValue placeholder='选择存储配置' />
                  </SelectTrigger>
                  <SelectContent>
                    {enabledStorages.map(s => (
                      <SelectItem key={s.id} value={s.id}>
                        {s.storagePlatform?.name ?? s.id}
                        {s.remark ? ` (${s.remark})` : ''}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                <div className='flex items-center gap-1'>
                  <Label className='shrink-0 text-xs text-muted-foreground'>权重</Label>
                  <Input
                    type='number'
                    min={1}
                    value={item.weight}
                    onChange={e => handleStorageChange(index, 'weight', parseInt(e.target.value) || 1)}
                    className='w-16'
                  />
                </div>
                <Button
                  type='button'
                  variant='ghost'
                  size='icon'
                  className='h-8 w-8 text-red-500 hover:text-red-700'
                  onClick={() => handleRemoveStorage(index)}
                >
                  <Trash2 className='h-4 w-4' />
                </Button>
              </div>
            ))}
          </div>
        </div>

        <DialogFooter>
          <DialogClose asChild>
            <Button variant='outline' disabled={isSubmitting}>取消</Button>
          </DialogClose>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? '保存中...' : '保存修改'}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
