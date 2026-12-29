import { ChangeDetectionStrategy, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MessageComponent } from '../message/message.component';
import { AgentService } from '../../services/agent.service';
import { Message, HealthResponse, WorkspaceInfo } from '../../models/index';

@Component({
  selector: 'app-chat-container',
  imports: [FormsModule, MessageComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './chat-container.component.html',
  styleUrl: './chat-container.component.scss'
})
export class ChatContainerComponent {
  private readonly agentService = inject(AgentService);
  private readonly messagesContainer = viewChild.required<ElementRef<HTMLElement>>('messagesContainer');
  private nextId = 0;

  readonly messages = signal<Message[]>([]);
  readonly inputText = signal('');
  readonly isLoading = signal(false);
  readonly health = signal<HealthResponse | null>(null);
  readonly workspace = signal<WorkspaceInfo | null>(null);
  readonly showSettings = signal(false);
  readonly newWorkspacePath = signal('');
  readonly showSidebar = signal(false);

  constructor() {
    this.loadHealth();
    this.loadWorkspace();
  }

  loadHealth(): void {
    this.agentService.getHealth().subscribe({
      next: health => this.health.set(health),
      error: err => console.error('Failed to load health:', err)
    });
  }

  loadWorkspace(): void {
    this.agentService.getWorkspace().subscribe({
      next: workspace => this.workspace.set(workspace),
      error: err => console.error('Failed to load workspace:', err)
    });
  }

  sendMessage(): void {
    const text = this.inputText();
    if (!text.trim() || this.isLoading()) {
      return;
    }

    this.inputText.set('');
    this.isLoading.set(true);
    this.messages.update(all => [
      ...all,
      this.createMessage(text, 'user'),
      { ...this.createMessage('', 'assistant'), isLoading: true }
    ]);
    this.scrollToBottom();

    this.agentService.runAgent(text).subscribe({
      next: response => {
        this.finish(response.reply);
        this.health.update(health => health && { ...health, memorySize: response.memory.length });
      },
      error: err => {
        console.error('Failed to run agent:', err);
        this.finish('Sorry, I encountered an error. Please try again.');
      }
    });
  }

  clearHistory(): void {
    if (!confirm('Are you sure you want to clear the conversation history?')) {
      return;
    }
    this.agentService.clearMemory().subscribe({
      next: () => {
        this.messages.set([]);
        this.health.update(health => health && { ...health, memorySize: 0 });
      },
      error: err => console.error('Failed to clear memory:', err)
    });
  }

  updateWorkspace(): void {
    const path = this.newWorkspacePath().trim();
    if (!path) {
      return;
    }
    this.agentService.setWorkspace(path).subscribe({
      next: () => {
        this.loadWorkspace();
        this.newWorkspacePath.set('');
        this.showSettings.set(false);
      },
      error: err => console.error('Failed to update workspace:', err)
    });
  }

  toggleSidebar(): void {
    this.showSidebar.update(open => !open);
  }

  toggleSettings(): void {
    this.showSettings.update(open => !open);
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  /** Replaces the loading placeholder with the final assistant message. */
  private finish(text: string): void {
    this.messages.update(all => [...all.filter(m => !m.isLoading), this.createMessage(text, 'assistant')]);
    this.isLoading.set(false);
    this.scrollToBottom();
  }

  private createMessage(text: string, author: Message['author']): Message {
    return { id: String(this.nextId++), text, author, timestamp: new Date() };
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const element = this.messagesContainer().nativeElement;
      element.scrollTop = element.scrollHeight;
    });
  }
}
