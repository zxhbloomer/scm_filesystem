import { type ChangeEvent, useState, useEffect } from 'react'
import { useQuery } from '@tanstack/react-query'
import { RefreshCw, Plus } from 'lucide-react'
import { getTokenPage } from '@/api/token'
import type { Token } from '@/types/token'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Separator } from '@/components/ui/separator'
import { TokenCard } from './components/TokenCard'
import { CreateTokenDialog } from './components/CreateTokenDialog'
import { EditTokenDialog } from './components/EditTokenDialog'

export default function TokenPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [debouncedSearch, setDebouncedSearch] = useState('')
  const [createDialogOpen, setCreateDialogOpen] = useState(false)
  const [editDialogOpen, setEditDialogOpen] = useState(false)
  const [editingToken, setEditingToken] = useState<Token | null>(null)

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedSearch(searchTerm), 300)
    return () => clearTimeout(timer)
  }, [searchTerm])

  const {
    data: pageResult,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ['tokenList', debouncedSearch],
    queryFn: () =>
      getTokenPage({
        name: debouncedSearch || undefined,
        pageCondition: { current: 1, size: 100 },
      }),
  })

  const tokens = pageResult?.records ?? []

  const handleSearch = (e: ChangeEvent<HTMLInputElement>) => {
    setSearchTerm(e.target.value)
  }

  const handleEdit = (token: Token) => {
    setEditingToken(token)
    setEditDialogOpen(true)
  }

  return (
    <div className='flex-1 space-y-4 p-4 pt-6 md:p-8'>
      {/* Filters and Actions */}
      <div className='flex items-end justify-between sm:items-center'>
        <div className='flex flex-col gap-4 sm:flex-row'>
          <Input
            placeholder='搜索令牌...'
            className='h-9 w-40 lg:w-[250px]'
            value={searchTerm}
            onChange={handleSearch}
          />
        </div>

        <div className='flex gap-2'>
          <Button variant='outline' size='icon' onClick={() => refetch()}>
            <RefreshCw className='h-4 w-4' />
          </Button>
          <Button onClick={() => setCreateDialogOpen(true)}>
            <Plus className='mr-2 h-4 w-4' />
            新建令牌
          </Button>
        </div>
      </div>

      <Separator className='shadow-sm' />

      {/* Content */}
      {isLoading ? (
        <div className='flex h-64 items-center justify-center'>
          <p className='text-muted-foreground'>加载中...</p>
        </div>
      ) : tokens.length === 0 ? (
        <div className='flex h-64 flex-col items-center justify-center rounded-lg border-2 border-dashed'>
          <p className='mb-4 text-muted-foreground'>
            {searchTerm ? '暂无匹配的令牌' : '暂无令牌'}
          </p>
          {!searchTerm && (
            <Button onClick={() => setCreateDialogOpen(true)}>
              <Plus className='mr-2 h-4 w-4' />
              新建第一个令牌
            </Button>
          )}
        </div>
      ) : (
        <ul className='faded-bottom no-scrollbar grid grid-cols-1 gap-4 overflow-auto pb-16 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4'>
          {tokens.map(token => (
            <TokenCard
              key={token.id}
              token={token}
              onRefresh={refetch}
              onEdit={handleEdit}
            />
          ))}
        </ul>
      )}

      <CreateTokenDialog
        open={createDialogOpen}
        onOpenChange={setCreateDialogOpen}
        onSuccess={refetch}
      />

      <EditTokenDialog
        open={editDialogOpen}
        onOpenChange={setEditDialogOpen}
        token={editingToken}
        onSuccess={refetch}
      />
    </div>
  )
}
