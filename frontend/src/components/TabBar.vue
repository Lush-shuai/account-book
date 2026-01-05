<template>
  <div class="tabbar">
    <div
      v-for="tab in tabs"
      :key="tab.path"
      :class="['tab-item', { active: currentPath === tab.path }]"
      @click="handleTabClick(tab)"
    >
      <div class="tab-icon">{{ tab.icon }}</div>
      <div class="tab-text">{{ tab.text }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

interface Tab {
  path: string
  icon: string
  text: string
}

const router = useRouter()
const route = useRoute()

const tabs: Tab[] = [
  { path: '/home', icon: '📱', text: '首页' },
  { path: '/statistics', icon: '📊', text: '统计' },
  { path: '/profile', icon: '👤', text: '我的' }
]

const currentPath = computed(() => route.path)

const handleTabClick = (tab: Tab) => {
  router.push(tab.path)
}
</script>

<style lang="scss" scoped>
.tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  display: flex;
  background-color: var(--card-bg);
  border-top: 1px solid var(--border-color);
  z-index: 1000;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: color 0.3s;

  &.active {
    color: var(--primary-color);
  }

  &:not(.active) {
    color: var(--text-secondary);
  }
}

.tab-icon {
  font-size: 20px;
  margin-bottom: 2px;
}

.tab-text {
  font-size: var(--font-size-small);
}
</style>
