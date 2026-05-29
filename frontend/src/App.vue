<!-- src/App.vue -->
<script setup>
import { RouterView } from 'vue-router'
</script>

<template>
  <!-- 整个系统的入口，这里不需要写导航栏，导航栏在 MainLayout 里 -->
  <RouterView />
</template>

<style>
/* 全局重置样式，去除默认的 margin/padding */
html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}
</style>