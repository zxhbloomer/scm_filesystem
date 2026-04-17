import { useState } from 'react'
import { userApi } from '@/api'
import { useAuth } from '@/contexts/auth-context'
import { User, Lock } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'

export default function LoginFormContent() {
  const navigate = useNavigate()
  const { login } = useAuth()
  const [loading, setLoading] = useState(false)
  const [formData, setFormData] = useState({
    username: '',
    password: '',
  })

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    try {
      // 1. form-data 登录，Spring Security 建立 Session
      await userApi.login(formData)

      // 2. 登录成功后获取用户信息（Session 已建立，Cookie 自动携带）
      const userInfo = await userApi.getUserInfo()

      // 3. 更新 Context 状态
      await login(userInfo)

      toast.success('登录成功')
      navigate('/')
    } catch (error: any) {
      if (error?.response?.status === 401) {
        toast.error('用户名或密码错误')
      } else if (!error?.isErrorShown) {
        toast.error('登录失败，请稍后重试')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className='space-y-6'>
      <div className='space-y-2 text-center'>
        <h3 className='text-2xl font-bold tracking-tight'>欢迎回来</h3>
        <p className='text-sm text-muted-foreground'>登录文件管理系统</p>
      </div>

      <div className='space-y-3'>
        <div className='relative'>
          <User className='absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground' />
          <Input
            id='username'
            type='text'
            placeholder='请输入用户名'
            value={formData.username}
            onChange={(e) =>
              setFormData({ ...formData, username: e.target.value })
            }
            className='h-11 pl-10'
            required
          />
        </div>
      </div>

      <div className='space-y-3'>
        <div className='relative'>
          <Lock className='absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground' />
          <Input
            id='password'
            type='password'
            placeholder='请输入密码'
            value={formData.password}
            onChange={(e) =>
              setFormData({ ...formData, password: e.target.value })
            }
            className='h-11 pl-10'
            required
          />
        </div>
      </div>

      <Button type='submit' className='h-11 w-full' disabled={loading}>
        {loading ? '登录中...' : '登录'}
      </Button>
    </form>
  )
}
