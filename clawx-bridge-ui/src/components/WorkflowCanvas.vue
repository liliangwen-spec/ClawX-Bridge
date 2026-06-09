<script setup lang="ts">
import { computed, ref } from 'vue'
import { VueFlow, type Connection, type Edge, type Node } from '@vue-flow/core'
import { Background } from '@vue-flow/background'
import { Controls } from '@vue-flow/controls'
import '@vue-flow/core/dist/style.css'
import '@vue-flow/core/dist/theme-default.css'
import '@vue-flow/controls/dist/style.css'
import { ElMessage } from 'element-plus'
import { saveWorkflow } from '@/api/workflow'
import type { WorkflowDefinitionPayload, WorkflowNodeData } from '@/types/workflow'

const chainId = ref('demo-chain-001')
const chainName = ref('用户画像查询链')

/** 初始演示：一个 HTTP 节点 + 一个 RPC 节点 */
const nodes = ref<Node[]>([
  {
    id: 'http-1',
    type: 'default',
    position: { x: 80, y: 120 },
    label: 'HTTP 网关',
    data: {
      label: 'HTTP 网关',
      type: 'http',
      config: {
        method: 'GET',
        url: '/api/users/{userId}',
      },
    },
  },
  {
    id: 'rpc-1',
    type: 'default',
    position: { x: 380, y: 120 },
    label: 'RPC 用户服务',
    data: {
      label: 'RPC 用户服务',
      type: 'rpc',
      config: {
        applicationName: 'user-center',
        interfaceName: 'com.demo.UserService',
        methodName: 'getProfile',
      },
    },
  },
])

const edges = ref<Edge[]>([
  {
    id: 'e-http-rpc',
    source: 'http-1',
    target: 'rpc-1',
    animated: true,
    label: 'THEN',
  },
])

function onConnect(connection: Connection) {
  edges.value.push({
    ...connection,
    id: `e-${connection.source}-${connection.target}`,
    animated: true,
  })
}

/** 将画布拓扑序列化为 LiteFlow EL 表达式（THEN 链式） */
const liteflowEl = computed(() => {
  if (edges.value.length === 0) {
    return nodes.value.map((n) => nodeToLiteflowComponent(n)).join(' THEN ')
  }
  const ordered = topologicalSort(nodes.value, edges.value)
  return ordered.map((n) => nodeToLiteflowComponent(n)).join(' THEN ')
})

function nodeToLiteflowComponent(node: Node): string {
  const data = node.data as WorkflowNodeData | undefined
  const type = data?.type ?? 'http'
  return type === 'rpc' ? 'demoRpcNode' : 'httpNode'
}

function topologicalSort(nodeList: Node[], edgeList: Edge[]): Node[] {
  const idToNode = new Map(nodeList.map((n) => [n.id, n]))
  const incoming = new Map<string, number>()
  nodeList.forEach((n) => incoming.set(n.id, 0))
  edgeList.forEach((e) => incoming.set(e.target, (incoming.get(e.target) ?? 0) + 1))

  const queue = nodeList.filter((n) => (incoming.get(n.id) ?? 0) === 0)
  const result: Node[] = []
  while (queue.length) {
    const current = queue.shift()!
    result.push(current)
    edgeList
      .filter((e) => e.source === current.id)
      .forEach((e) => {
        const count = (incoming.get(e.target) ?? 1) - 1
        incoming.set(e.target, count)
        if (count === 0) {
          const next = idToNode.get(e.target)
          if (next) queue.push(next)
        }
      })
  }
  return result.length ? result : nodeList
}

function addHttpNode() {
  const id = `http-${Date.now()}`
  nodes.value.push({
    id,
    type: 'default',
    position: { x: 120, y: 280 },
    label: 'HTTP',
    data: {
      label: 'HTTP 接口',
      type: 'http',
      config: { method: 'POST', url: '/api/example' },
    },
  })
}

function addRpcNode() {
  const id = `rpc-${Date.now()}`
  nodes.value.push({
    id,
    type: 'default',
    position: { x: 420, y: 280 },
    label: 'RPC',
    data: {
      label: 'RPC 接口',
      type: 'rpc',
      config: {
        applicationName: 'demo-app',
        interfaceName: 'com.demo.Service',
        methodName: 'invoke',
      },
    },
  })
}

const submitting = ref(false)
const lastPayload = ref<string>('')

async function submitWorkflow() {
  submitting.value = true
  try {
    const payload: WorkflowDefinitionPayload = {
      chainId: chainId.value,
      chainName: chainName.value,
      nodes: nodes.value.map((n) => {
        const data = n.data as WorkflowNodeData
        return { id: n.id, type: data.type, data }
      }),
      edges: edges.value.map((e) => ({
        id: e.id,
        source: e.source,
        target: e.target,
      })),
      liteflowEl: liteflowEl.value ? `THEN(${liteflowEl.value})` : 'THEN(demoRpcNode)',
    }
    await saveWorkflow(payload)
    lastPayload.value = JSON.stringify(payload, null, 2)
    ElMessage.success('工作流已提交后端')
  } catch (error) {
    console.error(error)
    ElMessage.error('提交失败，请确认后端已启动 (8080)')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="canvas-shell">
    <div class="toolbar">
      <el-input v-model="chainName" placeholder="链名称" style="width: 200px" />
      <el-button type="primary" plain @click="addHttpNode">+ HTTP 节点</el-button>
      <el-button type="success" plain @click="addRpcNode">+ RPC 节点</el-button>
      <el-button type="primary" :loading="submitting" @click="submitWorkflow">
        序列化并提交
      </el-button>
      <el-tag type="info">LiteFlow EL: {{ liteflowEl || 'THEN(demoRpcNode)' }}</el-tag>
    </div>

    <div class="flow-wrapper">
      <VueFlow
        v-model:nodes="nodes"
        v-model:edges="edges"
        fit-view-on-init
        @connect="onConnect"
      >
        <Background pattern-color="#94a3b8" :gap="16" />
        <Controls />
      </VueFlow>
    </div>

    <el-collapse v-if="lastPayload" class="payload-preview">
      <el-collapse-item title="最近提交的 JSON 载荷" name="payload">
        <pre>{{ lastPayload }}</pre>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<style scoped>
.canvas-shell {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 0px);
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid var(--el-border-color);
}
.flow-wrapper {
  flex: 1;
  min-height: 420px;
}
.payload-preview {
  margin: 0;
  border-top: 1px solid var(--el-border-color);
}
pre {
  margin: 0;
  padding: 12px;
  background: #0f172a;
  color: #e2e8f0;
  font-size: 12px;
  overflow: auto;
  max-height: 200px;
}
</style>
