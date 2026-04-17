import React, { Suspense } from 'react'
import { Card } from '@/components/ui/card'
import { AnimatedBeamDemo } from './components/AnimatedBeamDemo'
import LoginFormContent from './components/LoginFormContent'

const LoginPage: React.FC = () => {
  return (
    <div className='relative flex min-h-screen w-full items-center justify-center overflow-hidden bg-slate-50 p-4 md:p-8'>
      {/* 点阵背景 */}
      <div
        className='absolute inset-0 z-0'
        style={{
          backgroundImage: 'radial-gradient(#e2e8f0 1.5px, transparent 1.5px)',
          backgroundSize: '24px 24px',
        }}
      />
      <div className='absolute top-1/2 left-1/2 z-0 h-[500px] w-[500px] -translate-x-1/2 -translate-y-1/2 rounded-full bg-blue-100/50 blur-[120px]' />

      <div className='relative z-10 w-full max-w-5xl'>
        <Card className='gap-0 overflow-hidden rounded-3xl border border-white/60 bg-white/85 p-0 shadow-[0_20px_60px_rgba(15,23,42,0.08)] backdrop-blur-xl'>
          <div className='grid md:grid-cols-2'>
            {/* 左侧表单 */}
            <div className='p-6 md:p-10'>
              <Suspense
                fallback={
                  <div className='flex h-[240px] items-center justify-center'>
                    <div className='h-6 w-6 animate-spin rounded-full border-2 border-blue-500 border-t-transparent' />
                  </div>
                }
              >
                <LoginFormContent />
              </Suspense>
            </div>

            {/* 右侧视觉区 */}
            <div className='relative hidden min-h-full items-center justify-center bg-linear-to-b from-sidebar-primary/12 via-muted/45 to-muted/25 md:flex'>
              <div
                className='absolute inset-0 bg-linear-to-br from-primary/10 to-transparent'
                aria-hidden
              />
              <div className='absolute inset-y-0 left-0 w-px bg-border/70' />
              <div className='relative w-full max-w-sm opacity-80'>
                <AnimatedBeamDemo />
              </div>
            </div>
          </div>
        </Card>

        <div className='mt-8 flex flex-col items-center gap-3 text-xs text-slate-400'>
          <p>© 2026 文件管理系统</p>
        </div>
      </div>
    </div>
  )
}

export default LoginPage
