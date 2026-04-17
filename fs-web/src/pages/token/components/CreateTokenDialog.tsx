import { useState, useEffect } from 'react'
import { useQuery } from '@tanstack/react-query'
import type { CreateTokenParams, TokenStorageItem } from '@/types/token'
import { Plus, Trash2, AlertCircle } from 'lucide-react'
import { toast } from 'sonner'
import { createToken } from '@/api/token'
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

interface CreateTokenDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSuccess: () => void
}

const defaultForm: CreateTokenParams = {
  name: '',
  strategy: 'weight',
  expire_time: '',
  allow_ips: '',
  quota: 0,
  remark: '',
  storages: [],
}

export function CreateTokenDialog({ open, onOpenChange, onSuccess }: CreateTokenDialogProps) {
  const [form, setForm] = useState<CreateTokenParams>(defaultForm)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [errors, setErrors] = useState<Record<string, string>>({})

  const { data: storageSettings = [] } = useQuery({
    queryKey: ['userStorageSettings'],
    queryFn: getUserStorageSettings,
    enabled: open,
  })

  useEffect(() => {
    if (!open) {
      setForm(defaultForm)
      setErrors({})
    }
  }, [open])

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}
    if (!form.name.trim()) newErrors.name = '请输入令牌名称'
    if ((form.storages ?? []).length === 0) newErrors.storages = '请至少添加一个存储配置'
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleAddStorage = () => {
    setForm(prev => ({
      ...prev,
      storages: [...(prev.storages ?? []), { setting_id: '', weight: 1 }],
    }))
  }

  const handleRemoveStorage = (index: number) => {
    setForm(prev => ({
      ...prev,
      storages: (prev.storages ?? []).filter((_, i) => i !== index),
    }))
  }

  const handleStorageChange = (index: number, field: keyof TokenStorageItem, value: string | number) => {
    setForm(prev => {
      const storages = [...(prev.storages ?? [])]
      storages[index] = { ...storages[index], [field]: value }
      return { ...prev, storages }
    })
    if (errors.storages) setErrors(prev => ({ ...prev, storages: '' }))
  }

  const handleSubmit = async () => {
    if (!validate()) return
    setIsSubmitting(true)
    try {
      const payload: CreateTokenParams = {
        ...form,
        quota: form.quota ?? 0,
        expire_time: form.expire_time || undefined,
        allow_ips: form.allow_ips || undefined,
        remark: form.remark || undefined,
      }
      await createToken(payload)
      toast.success(`令牌 "${form.name}" 创建成功`)
      onSuccess()
      onOpenChange(false)
    } finally {
      setIsSubmitting(false)
    }
  }

  const enabledStorages = storageSettings.filter(s => s.enabled)

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className='max-h-[85vh] max-w-2xl overflow-y-auto'>
        <DialogHeader>
          <DialogTitle>新建令牌</DialogTitle>
        </DialogHeader>

        <div className='space-y-4 px-1 pb-2'>
          {/* 基本信息 */}
          <div className='space-y-2'>
            <Label htmlFor='create-name'>
              令牌名称 <span className='text-red-500'>*</span>
            </Label>
            <Input
              id='create-name'
              value={form.name}
              onChange={e => {
                setForm(prev => ({ ...prev, name: e.target.value }))
                if (errors.name) setErrors(prev => ({ ...prev, name: '' }))
              }}
              placeholder='例如：生产环境上传令牌'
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
                onValueChange={v => setForm(prev => ({ ...prev, strategy: v as 'weight' | 'failover' }))}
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
              <Label htmlFor='create-quota'>调用次数限制（0=无限制）</Label>
              <Input
                id='create-quota'
                type='number'
                min={0}
                value={form.quota ?? 0}
                onChange={e => setForm(prev => ({ ...prev, quota: parseInt(e.target.value) || 0 }))}
              />
            </div>
          </div>

          <div className='space-y-2'>
            <Label htmlFor='create-expire'>过期时间（留空=永不过期）</Label>
            <Input
              id='create-expire'
              type='datetime-local'
              value={form.expire_time ?? ''}
              onChange={e => setForm(prev => ({ ...prev, expire_time: e.target.value }))}
            />
          </div>

          <div className='space-y-2'>
            <Label htmlFor='create-ips'>IP 白名单（每行一个，留空=不限制）</Label>
            <Textarea
              id='create-ips'
              value={form.allow_ips ?? ''}
              onChange={e => setForm(prev => ({ ...prev, allow_ips: e.target.value }))}
              placeholder={'192.168.1.1\n10.0.0.0/24'}
              rows={3}
            />
          </div>

          <div className='space-y-2'>
            <Label htmlFor='create-remark'>备注</Label>
            <Input
              id='create-remark'
              value={form.remark ?? ''}
              onChange={e => setForm(prev => ({ ...prev, remark: e.target.value }))}
              placeholder='可选备注信息'
            />
          </div>

          <Separator />

          {/* 关联存储配置 */}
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

            {enabledStorages.length === 0 && (
              <p className='text-sm text-muted-foreground'>暂无已启用的存储配置，请先在云存储配置页面启用配置</p>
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
            {isSubmitting ? '创建中...' : '创建令牌'}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
