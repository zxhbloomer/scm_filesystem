import { useState } from 'react'
import type { Token } from '@/types/token'
import { Key, Copy, Check, RefreshCw, Trash2, Settings, Power } from 'lucide-react'
import { toast } from 'sonner'
import { deleteToken, resetTokenSecretKey, toggleTokenStatus } from '@/api/token'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip'
import { ConfirmDialog } from '@/components/confirm-dialog'

interface TokenCardProps {
  token: Token
  onRefresh: () => void
  onEdit: (token: Token) => void
}

export function TokenCard({ token, onRefresh, onEdit }: TokenCardProps) {
  const [isLoading, setIsLoading] = useState(false)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [toggleDialogOpen, setToggleDialogOpen] = useState(false)
  const [resetDialogOpen, setResetDialogOpen] = useState(false)
  const [copiedKey, setCopiedKey] = useState(false)
  const [newSecretKey, setNewSecretKey] = useState<string | null>(null)

  const isEnabled = token.status === 1

  const isExpired = token.expire_time
    ? new Date(token.expire_time) < new Date()
    : false

  const handleCopyKey = async () => {
    try {
      await navigator.clipboard.writeText(token.secret_key)
      setCopiedKey(true)
      setTimeout(() => setCopiedKey(false), 2000)
      toast.success('密钥已复制')
    } catch {
      toast.error('复制失败')
    }
  }

  const handleDelete = async () => {
    setIsLoading(true)
    try {
      await deleteToken(token.id)
      toast.success(`令牌 "${token.name}" 已删除`)
      onRefresh()
      setDeleteDialogOpen(false)
    } finally {
      setIsLoading(false)
    }
  }

  const handleToggle = async () => {
    const newStatus = isEnabled ? 0 : 1
    setIsLoading(true)
    try {
      await toggleTokenStatus(token.id, newStatus)
      toast.success(newStatus === 1 ? `令牌 "${token.name}" 已启用` : `令牌 "${token.name}" 已禁用`)
      onRefresh()
      setToggleDialogOpen(false)
    } finally {
      setIsLoading(false)
    }
  }

  const handleReset = async () => {
    setIsLoading(true)
    try {
      const key = await resetTokenSecretKey(token.id)
      setNewSecretKey(key as unknown as string)
      setResetDialogOpen(false)
      onRefresh()
    } finally {
      setIsLoading(false)
    }
  }

  const quotaText = token.quota > 0
    ? `${token.used_quota} / ${token.quota}`
    : '无限制'

  const expireText = token.expire_time
    ? new Date(token.expire_time).toLocaleDateString('zh-CN')
    : '永不过期'

  return (
    <>
      <li className='rounded-lg border p-4 hover:shadow-md'>
        {/* Header */}
        <div className='mb-3 flex items-center justify-between'>
          <TooltipProvider>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className='flex size-10 cursor-help items-center justify-center rounded-lg bg-muted p-2'>
                  <Key className='h-5 w-5' />
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <p className='text-xs'>ID: {token.id}</p>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>
          <div className='flex gap-1.5'>
            {isExpired && (
              <Badge variant='destructive'>已过期</Badge>
            )}
            <Badge
              variant={isEnabled ? 'default' : 'secondary'}
              className={
                isEnabled && !isExpired
                  ? 'border-blue-200 bg-blue-50 text-blue-700 hover:bg-blue-50 dark:border-blue-800 dark:bg-blue-950 dark:text-blue-300'
                  : ''
              }
            >
              {isEnabled ? '已启用' : '已禁用'}
            </Badge>
          </div>
        </div>

        {/* Content */}
        <div className='mb-3'>
          <h2 className='mb-1 font-semibold'>{token.name}</h2>
          <div className='mb-1 flex items-center gap-1.5'>
            <code className='flex-1 truncate rounded bg-muted px-1.5 py-0.5 text-xs font-mono'>
              {token.secret_key}
            </code>
            <Button variant='ghost' size='icon' className='h-6 w-6 shrink-0' onClick={handleCopyKey}>
              {copiedKey ? <Check className='h-3 w-3 text-green-600' /> : <Copy className='h-3 w-3' />}
            </Button>
          </div>
          <div className='grid grid-cols-2 gap-1 text-xs text-muted-foreground'>
            <span>策略: {token.strategy === 'failover' ? '故障转移' : '权重'}</span>
            <span>调用: {quotaText}</span>
            <span className={isExpired ? 'text-red-500' : ''}>到期: {expireText}</span>
            <span>存储: {token.storages?.length ?? '-'} 个</span>
          </div>
          {token.remark && (
            <p className='mt-1 truncate text-xs text-muted-foreground'>{token.remark}</p>
          )}
        </div>

        {/* Actions */}
        <div className='flex items-center gap-2'>
          <Button
            variant={isEnabled ? 'outline' : 'default'}
            size='sm'
            onClick={() => setToggleDialogOpen(true)}
            disabled={isLoading}
          >
            <Power className='mr-1 h-3 w-3' />
            {isEnabled ? '禁用' : '启用'}
          </Button>
          <div className='h-6 w-px bg-border' />
          <Button variant='outline' size='sm' className='flex-1' onClick={() => onEdit(token)}>
            <Settings className='mr-1.5 h-3 w-3' />
            编辑
          </Button>
          <Button
            variant='outline'
            size='sm'
            className='flex-1'
            onClick={() => setResetDialogOpen(true)}
            disabled={isLoading}
          >
            <RefreshCw className='mr-1.5 h-3 w-3' />
            重置密钥
          </Button>
          <Button
            variant='outline'
            size='sm'
            className='flex-1 text-red-600 hover:border-red-300 hover:text-red-700'
            onClick={() => setDeleteDialogOpen(true)}
          >
            <Trash2 className='mr-1.5 h-3 w-3' />
            删除
          </Button>
        </div>
      </li>

      <ConfirmDialog
        destructive
        open={deleteDialogOpen}
        onOpenChange={setDeleteDialogOpen}
        handleConfirm={handleDelete}
        isLoading={isLoading}
        title='确认删除令牌'
        desc={`删除后，使用此令牌的外部系统将无法继续上传文件。确定要删除 "${token.name}" 吗？`}
        confirmText={isLoading ? '删除中...' : '确认删除'}
        cancelBtnText='取消'
      />

      <ConfirmDialog
        open={toggleDialogOpen}
        onOpenChange={setToggleDialogOpen}
        handleConfirm={handleToggle}
        isLoading={isLoading}
        title={isEnabled ? '确认禁用令牌' : '确认启用令牌'}
        desc={isEnabled
          ? `禁用后，使用此令牌的外部系统将无法上传文件。确定要禁用 "${token.name}" 吗？`
          : `启用后，外部系统可以使用此令牌上传文件。确定要启用 "${token.name}" 吗？`
        }
        confirmText={isLoading ? '处理中...' : `确认${isEnabled ? '禁用' : '启用'}`}
        cancelBtnText='取消'
      />

      <ConfirmDialog
        open={resetDialogOpen}
        onOpenChange={setResetDialogOpen}
        handleConfirm={handleReset}
        isLoading={isLoading}
        title='确认重置密钥'
        desc={`重置后，旧密钥将立即失效，使用旧密钥的外部系统需要更新配置。确定要重置 "${token.name}" 的密钥吗？`}
        confirmText={isLoading ? '重置中...' : '确认重置'}
        cancelBtnText='取消'
      />

      {/* 新密钥展示弹窗 */}
      <Dialog open={!!newSecretKey} onOpenChange={() => setNewSecretKey(null)}>
        <DialogContent className='sm:max-w-[480px]'>
          <DialogHeader>
            <DialogTitle>密钥已重置</DialogTitle>
          </DialogHeader>
          <div className='space-y-3 px-1'>
            <p className='text-sm text-muted-foreground'>
              请立即复制新密钥，关闭后将无法再次查看完整密钥。
            </p>
            <div className='flex items-center gap-2 rounded-md border bg-muted p-3'>
              <code className='flex-1 break-all text-xs font-mono'>{newSecretKey}</code>
              <Button
                variant='outline'
                size='icon'
                className='h-8 w-8 shrink-0'
                onClick={async () => {
                  if (!newSecretKey) return
                  await navigator.clipboard.writeText(newSecretKey)
                  toast.success('已复制')
                }}
              >
                <Copy className='h-4 w-4' />
              </Button>
            </div>
          </div>
          <DialogFooter>
            <Button onClick={() => setNewSecretKey(null)}>我已复制，关闭</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  )
}
