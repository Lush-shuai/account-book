<template>
  <router-view />
  <Toast />
</template>

<script setup lang="ts">
import Toast from '@/components/Toast.vue'
</script>

<style lang="scss">
#app {
  width: 100%;
  height: 100vh;
  background-color: var(--bg-color);
}
</style>
