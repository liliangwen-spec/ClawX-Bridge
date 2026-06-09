/** 画布节点类型 */
export type NodeType = 'http' | 'rpc'

export interface WorkflowNodeData {
  label: string
  type: NodeType
  /** HTTP: url/method; RPC: application/interface/method */
  config: Record<string, string>
}

export interface WorkflowEdgePayload {
  id: string
  source: string
  target: string
}

export interface WorkflowNodePayload {
  id: string
  type: NodeType
  data: WorkflowNodeData
}

/** 提交给后端的 LiteFlow 工作流定义 */
export interface WorkflowDefinitionPayload {
  chainId: string
  chainName: string
  nodes: WorkflowNodePayload[]
  edges: WorkflowEdgePayload[]
  liteflowEl: string
}
