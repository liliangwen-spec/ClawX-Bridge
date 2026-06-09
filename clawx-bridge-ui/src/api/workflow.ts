import axios from 'axios'
import type { WorkflowDefinitionPayload } from '@/types/workflow'

const client = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

export async function saveWorkflow(definition: WorkflowDefinitionPayload) {
  const { data } = await client.post<WorkflowDefinitionPayload>('/workflows', definition)
  return data
}
