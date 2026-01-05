<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { toast } from '@/components/useToast'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

// Mock uni API for web development
const mockUniApi = {
  login: (options: any) => Promise.resolve({ code: '123' }),
  chooseImage: (options: any) => Promise.resolve({ tempFilePath: '/mock/path' }),
  uploadFile: (options: any) => Promise.resolve({ data: '/mock/avatar.png' }),
  setStorage: (key: string, value: any) => Promise.resolve()
}

interface LoginResponse {
  token: string
  userInfo: {
    id: number
    nickname: string
    avatar?: string
    phone?: string
  }
}

interface User {
  id: number
  nickname: string
  avatar: string
  phone?: string
}

const handleWeChatLogin = async () => {
  console.log('🔵 开始微信登录...')
  try {
    // 模拟微信登录（实际项目使用 uni.login）
    console.log('🔵 调用 mockUniApi.login...')
    const { code } = await mockUniApi.login({ provider: 'weixin' })
    console.log('✅ 获取到 code:', code)

    console.log('🔵 调用后端登录接口...')
    const response = await request.post<LoginResponse>('/user/login', { code })
    console.log('✅ 登录响应:', response)

    // 保存 token 和用户信息
    userStore.setToken(response.data.token)
    userStore.setUser(response.data.userInfo)
    
    // 直接保存到 localStorage
    localStorage.setItem('token', response.data.token)
    localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
    
    console.log('✅ 已保存用户信息:', response.data.userInfo)

    toast.success('登录成功')
    console.log('✅ 准备跳转到首页')
    router.push('/')
  } catch (error) {
    console.error('❌ Login failed:', error)
    // 错误已由 request 层统一处理
  }
}

const avatarText = computed(() => {
  return userStore.user?.nickname?.charAt(0)?.toUpperCase() || 'U'
})

const handleChooseAvatar = async () => {
  try {
    const result = await mockUniApi.chooseImage({})
    const { data: avatarUrl } = await mockUniApi.uploadFile({
      url: '/api/upload',
      filePath: result.tempFilePath
    })

    await request.put('/user/info', { avatar: avatarUrl })
    await refreshUserInfo()
    toast.success('头像更新成功')
  } catch (error) {
    console.error('Avatar update failed:', error)
    toast.error('头像更新失败')
  }
}

const handleNicknameUpdate = async () => {
  if (!editNickname.value.trim()) {
    toast.warning('请输入昵称')
    return
  }

  try {
    await request.put('/user/info', { nickname: editNickname.value })
    await refreshUserInfo()
    showEditNickname.value = false
    toast.success('昵称修改成功')
  } catch (error) {
    console.error('Nickname update failed:', error)
    toast.error('昵称修改失败')
  }
}

const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    userStore.logout()
    router.push('/login')
    toast.success('已退出登录')
  }
}

const showEditNickname = ref(false)
const editNickname = ref('')

const openEditNickname = () => {
  editNickname.value = userStore.user?.nickname || ''
  showEditNickname.value = true
}

const refreshUserInfo = async () => {
  const { data } = await request.get('/user/info')
  userStore.setUser(data)
  localStorage.setItem('userInfo', JSON.stringify(data))
}
</script>

<template>
  <div class="login-page">
    <div class="login-content">
      <div class="logo">
        <div class="logo-icon">记账本</div>
      </div>
      
      <div class="welcome-text">
        <h1>欢迎使用</h1>
        <p>请使用微信登录</p>
      </div>

      <button class="wechat-login-btn" @click="handleWeChatLogin">
        <span class="icon">👋</span>
        <span>微信一键登录</span>
      </button>

      <div class="tips">
        <p>登录即表示同意</p>
        <a href="#">《用户协议》</a>
        <span>和</span>
        <a href="#">《隐私政策》</a>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-content {
  text-align: center;
  max-width: 400px;
  width: 100%;
}

.logo {
  margin-bottom: 40px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: white;
  border-radius: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.welcome-text {
  margin-bottom: 60px;
  color: white;
}

.welcome-text h1 {
  font-size: 32px;
  margin-bottom: 10px;
}

.welcome-text p {
  font-size: 16px;
  opacity: 0.9;
}

.wechat-login-btn {
  width: 100%;
  padding: 16px;
  background: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.wechat-login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.15);
}

.wechat-login-btn .icon {
  font-size: 24px;
}

.tips {
  margin-top: 40px;
  font-size: 12px;
  color: white;
  opacity: 0.8;
}

.tips a {
  color: white;
  text-decoration: underline;
}
</style>