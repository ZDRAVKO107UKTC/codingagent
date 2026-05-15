export interface Message {
  id: string;
  text: string;
  author: 'user' | 'assistant';
  timestamp: Date;
  isLoading?: boolean;
}

export interface AgentResponse {
  reply: string;
  memory: string[];
  workspace: string;
  model: string;
}

export interface HealthResponse {
  status: string;
  workspace: string;
  workspaceExists: boolean;
  memorySize: number;
  model: string;
}

export interface WorkspaceInfo {
  path: string;
  exists: boolean;
}
