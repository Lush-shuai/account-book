<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import TopBar from '@/components/TopBar.vue'
import Card from '@/components/Card.vue'
import Button from '@/components/Button.vue'
import TabBar from '@/components/TabBar.vue'
import { toast } from '@/components/useToast'
import request from '@/utils/request'

// Mock uni API for web development
const mockUniApi = {
  chooseImage: (options: any) => Promise.resolve({ tempFilePath: '/mock/path' }),
  uploadFile: (options: any) => Promise.resolve({ data: '/mock/avatar.png' })
}

const router = useRouter()
const userStore = useUserStore()

onMounted(() => {
  userStore.initFromStorage()
})

interface User {
  id: number
  nickname: string
  avatar: string
  phone?: string
}

const showEditNickname = ref(false)
const editNickname = ref('')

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
    // 错误已由 request 层统一处理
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
    // 错误已由 request 层统一处理
  }
}

const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    userStore.logout()
    router.push('/login')
    toast.success('已退出登录')
  }
}

const refreshUserInfo = async () => {
  const { data } = await request.get('/user/info')
  userStore.setUser(data)
  localStorage.setItem('userInfo', JSON.stringify(data))
}

const openEditNickname = () => {
  editNickname.value = userStore.user?.nickname || ''
  showEditNickname.value = true
}
</script>

<template>
  <div class="profile-page">
    <TopBar title="我的" />
    
    <div class="profile-content">
      <Card class="user-info-card">
        <div class="avatar-section">
          <div class="avatar" @click="handleChooseAvatar">
            <img v-if="userStore.user?.avatar" :src="userStore.user.avatar" alt="avatar" />
            <span v-else class="avatar-text">{{ avatarText }}</span>
          </div>
          <div class="user-details">
            <div class="nickname">{{ userStore.user?.nickname || '未设置' }}</div>
            <div class="phone">{{ userStore.user?.phone || '未绑定手机' }}</div>
          </div>
        </div>
      </Card>

      <Card class="menu-card">
        <div class="menu-item" @click="router.push('/category')">
          <div class="menu-icon" style="background: #3B82F6;">📁</div>
          <span class="menu-text">分类管理</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item" @click="router.push('/account')">
          <div class="menu-icon" style="background: #10AEFF;">💳</div>
          <span class="menu-text">账户管理</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #FA5151;">💰</div>
          <span class="menu-text">预算设置</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #FFA502;">📊</div>
          <span class="menu-text">数据导出</span>
          <span class="arrow">›</span>
        </div>
      </Card>

      <Card class="menu-card">
        <div class="menu-item" @click="openEditNickname">
          <div class="menu-icon" style="background: #2ED573;">👤</div>
          <span class="menu-text">个人信息</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #FF6B6B;">🔔</div>
          <span class="menu-text">提醒设置</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #5F27CD;">☁️</div>
          <span class="menu-text">数据备份</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #70A1FF;">⚙️</div>
          <span class="menu-text">设置</span>
          <span class="arrow">›</span>
        </div>
        <div class="menu-item">
          <div class="menu-icon" style="background: #CED6E0;">ℹ️</div>
          <span class="menu-text">关于我们</span>
          <span class="arrow">›</span>
        </div>
      </Card>

      <Button class="logout-btn" @click="handleLogout">退出登录</Button>
    </div>

    <TabBar />

    <!-- 编辑昵称弹窗 -->
    <div v-if="showEditNickname" class="modal-overlay" @click="showEditNickname = false">
      <div class="modal-content" @click.stop>
        <h3>修改昵称</h3>
        <input v-model="editNickname" placeholder="请输入昵称" />
        <div class="modal-actions">
          <Button @click="showEditNickname = false">取消</Button>
          <Button @click="handleNicknameUpdate">确定</Button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px;
}

.profile-content {
  padding: 16px;
}

.user-info-card {
  margin-bottom: 16px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  overflow: hidden;
  background: #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-text {
  font-size: 24px;
  color: #666;
}

.user-details {
  flex: 1;
}

.nickname {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.phone {
  font-size: 14px;
  color: #999;
}

.menu-card {
  margin-bottom: 16px;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 18px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background: #f9f9f9;
}

.menu-icon {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  margin-right: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.menu-text {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.arrow {
  font-size: 20px;
  color: #ccc;
}

.logout-btn {
  width: 100%;
  margin-top: 32px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  padding: 24px;
  width: 80%;
  max-width: 400px;
}

.modal-content h3 {
  margin-bottom: 16px;
  text-align: center;
}

.modal-content input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  margin-bottom: 16px;
  font-size: 14px;
}

.modal-actions {
  display: flex;
  gap: 12px;
}

.modal-actions button {
  flex: 1;
}
</style>
