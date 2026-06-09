<script setup lang="ts">
import { ref } from 'vue'

const toolName = ref('query_user_profile')
const apiKeys = ref('demo-key-001')
const roles = ref<string[]>(['AI_AGENT'])
const desensitizeFields = ref<string[]>(['password', 'secret', 'amount_hidden'])
</script>

<template>
  <div class="page">
    <h1>AI Tool 监控与鉴权</h1>
    <p class="desc">配置 API Key / 角色对工具的调用权限，并勾选需脱敏的数据列。</p>

    <el-card class="card">
      <el-form label-width="120px">
        <el-form-item label="Tool 名称">
          <el-input v-model="toolName" />
        </el-form-item>
        <el-form-item label="授权 API Key">
          <el-input v-model="apiKeys" placeholder="逗号分隔" />
        </el-form-item>
        <el-form-item label="允许角色">
          <el-checkbox-group v-model="roles">
            <el-checkbox label="AI_AGENT" />
            <el-checkbox label="HUMAN" />
            <el-checkbox label="ADMIN" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="脱敏字段">
          <el-select v-model="desensitizeFields" multiple style="width: 100%">
            <el-option label="password" value="password" />
            <el-option label="secret" value="secret" />
            <el-option label="amount_hidden" value="amount_hidden" />
            <el-option label="phone" value="phone" />
            <el-option label="id_card" value="id_card" />
          </el-select>
        </el-form-item>
        <el-alert
          title="AI_AGENT 角色调用 MCP 时，后端 Jackson 树模型将自动裁剪已选敏感字段。"
          type="info"
          :closable="false"
          show-icon
        />
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page {
  padding: 24px;
}
.desc {
  color: #64748b;
}
.card {
  max-width: 720px;
}
</style>
