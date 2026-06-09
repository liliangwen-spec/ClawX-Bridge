<script setup lang="ts">
import WorkflowCanvas from '@/components/WorkflowCanvas.vue'
</script>

<template>
  <div class="page">
    <header class="page-header">
      <h1>工作流编排画布</h1>
      <p>拖拽 HTTP / RPC 节点，连接为 LiteFlow 规则并提交后端持久化。</p>
    </header>
    <WorkflowCanvas />
  </div>
</template>

<style scoped>
.page-header {
  padding: 20px 24px 0;
}
.page-header h1 {
  margin: 0 0 8px;
  font-size: 22px;
}
.page-header p {
  margin: 0;
  color: #64748b;
}
</style>
