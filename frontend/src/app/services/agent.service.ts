import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AgentResponse, HealthResponse, WorkspaceInfo } from '../models/index';

@Injectable({
  providedIn: 'root'
})
export class AgentService {
  private readonly http = inject(HttpClient);

  runAgent(prompt: string): Observable<AgentResponse> {
    return this.http.post<AgentResponse>('/api/agent', { prompt });
  }

  getHealth(): Observable<HealthResponse> {
    return this.http.get<HealthResponse>('/api/agent/health');
  }

  getWorkspace(): Observable<WorkspaceInfo> {
    return this.http.get<WorkspaceInfo>('/api/workspace');
  }

  setWorkspace(path: string): Observable<unknown> {
    return this.http.post('/api/workspace', { path });
  }

  getMemory(): Observable<string[]> {
    return this.http.get<string[]>('/api/memory');
  }

  clearMemory(): Observable<string> {
    // The backend answers with plain text, which the default JSON parser would reject.
    return this.http.delete('/api/memory', { responseType: 'text' });
  }
}
