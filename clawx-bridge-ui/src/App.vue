<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">ClawX-Bridge</div>
      <el-menu router :default-active="$route.path" class="menu">
        <el-menu-item index="/services">服务注册</el-menu-item>
        <el-menu-item index="/workflow">工作流编排</el-menu-item>
        <el-menu-item index="/tools">Tool 鉴权</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main class="main">
      <RouterView />
    </el-main>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}
.aside {
  border-right: 1px solid var(--el-border-color);
  background: #0f172a;
  color: #e2e8f0;
}
.brand {
  font-weight: 700;
  font-size: 18px;
  padding: 20px 16px;
  letter-spacing: 0.5px;
}
.menu {
  border-right: none;
  background: transparent;
}
.main {
  background: #f8fafc;
  padding: 0;
}
</style>
