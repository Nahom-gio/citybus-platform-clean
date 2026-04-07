export interface WorkflowTask {
  id: number;
  instanceId: number;
  nodeKey: string;
  status: string;
  dueAt: string;
  escalated: boolean;
  traceId: string;
}
