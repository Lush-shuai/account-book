<template>
  <div class="top-bar">
    <div class="left">
      <slot name="left" />
    </div>
    <div class="title">{{ title }}</div>
    <div class="right" v-if="showUser && userStore.user">
      <div class="user-avatar" @click="handleGoToProfile">
        <img v-if="userStore.user?.avatar" :src="userStore.user.avatar" />
        <span v-else>{{ userText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

defineProps<{
  title: string
  showUser?: boolean
}>()

const userStore = useUserStore()
const router = useRouter()

const userText = computed(() => userStore.user?.nickname?.charAt(0)?.toUpperCase() || 'U')

const handleGoToProfile = () => {
  router.push('/profile')
}
</script>

<style lang="scss" scoped>
.top-bar {
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 var(--spacing-md);
  background-color: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
}

.left {
  position: absolute;
  left: var(--spacing-md);
}

.right {
  position: absolute;
  right: var(--spacing-md);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.title {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--text-primary);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--primary-color);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}
</style>
