<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

interface ServiceForm {
  name: string
  protocol: 'HTTP' | 'RPC'
  endpoint: string
  inputSchema: string
  outputSchema: string
}

const form = reactive<ServiceForm>({
  name: '',
  protocol: 'HTTP',
  endpoint: '',
  inputSchema: '{\n  "type": "object"\n}',
  outputSchema: '{\n  "type": "object"\n}',
})

const services = ref<ServiceForm[]>([])

function registerService() {
  if (!form.name || !form.endpoint) {
    ElMessage.warning('请填写服务名称与端点')
    return
  }
  services.value.push({ ...form })
  ElMessage.success(`已注册 ${form.protocol} 服务: ${form.name}`)
  form.name = ''
  form.endpoint = ''
}
</script>

<template>
  <div class="page">
    <h1>服务注册</h1>
    <p class="desc">录入传统 HTTP / Dubbo(gRPC) RPC 接口定义，供画布节点引用。</p>

    <el-card class="card">
      <el-form label-width="100px">
        <el-form-item label="服务名称">
          <el-input v-model="form.name" placeholder="user-profile-api" />
        </el-form-item>
        <el-form-item label="协议">
          <el-radio-group v-model="form.protocol">
            <el-radio-button label="HTTP" />
            <el-radio-button label="RPC" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="端点">
          <el-input
            v-model="form.endpoint"
            :placeholder="form.protocol === 'HTTP' ? 'GET /api/users' : 'com.demo.UserService#getProfile'"
          />
        </el-form-item>
        <el-form-item label="入参 Schema">
          <el-input v-model="form.inputSchema" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="出参 Schema">
          <el-input v-model="form.outputSchema" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="registerService">注册服务</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-table :data="services" stripe class="table" v-if="services.length">
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="protocol" label="协议" width="100" />
      <el-table-column prop="endpoint" label="端点" />
    </el-table>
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
  margin-bottom: 24px;
}
.table {
  max-width: 960px;
}
</style>
