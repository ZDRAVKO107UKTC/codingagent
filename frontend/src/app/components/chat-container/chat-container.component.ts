import { Component, OnInit, ViewChild, ElementRef, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MessageComponent } from '../message/message.component';
import { AgentService } from '../../services/agent.service';
import { Message, HealthResponse, WorkspaceInfo } from '../../models/index';
import { v4 as uuidv4 } from 'uuid';

@Component({
  selector: 'app-chat-container',
  standalone: true,
  imports: [CommonModule, FormsModule, MessageComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './chat-container.component.html',
  styleUrls: ['./chat-container.component.scss']
})
export class ChatContainerComponent implements OnInit {
  @ViewChild('messagesContainer') messagesContainer!: ElementRef;
  @ViewChild('inputField') inputField!: ElementRef;

  messages: Message[] = [];
  inputText: string = '';
  isLoading: boolean = false;
  health: HealthResponse | null = null;
  workspace: WorkspaceInfo | null = null;
  showSettings: boolean = false;
  newWorkspacePath: string = '';
  showSidebar: boolean = false;
  
  constructor(private agentService: AgentService) { }

  ngOnInit(): void {
    this.loadHealth();
    this.loadWorkspace();
  }

  loadHealth(): void {
    this.agentService.getHealth().subscribe({
      next: (health) => {
        this.health = health;
      },
      error: (err) => console.error('Failed to load health:', err)
    });
  }

  loadWorkspace(): void {
    this.agentService.getWorkspace().subscribe({
      next: (workspace) => {
        this.workspace = workspace;
      },
      error: (err) => console.error('Failed to load workspace:', err)
    });
  }

  sendMessage(): void {
    if (!this.inputText.trim() || this.isLoading) {
      return;
    }

    const userMessage: Message = {
      id: uuidv4(),
      text: this.inputText,
      author: 'user',
      timestamp: new Date()
    };

    this.messages.push(userMessage);
    this.inputText = '';
    this.isLoading = true;

    const loadingMessage: Message = {
      id: uuidv4(),
      text: '',
      author: 'assistant',
      timestamp: new Date(),
      isLoading: true
    };

    this.messages.push(loadingMessage);

    this.agentService.runAgent(userMessage.text).subscribe({
      next: (response) => {
        // Remove loading message
        const loadingIndex = this.messages.findIndex(m => m.isLoading);
        if (loadingIndex >= 0) {
          this.messages.splice(loadingIndex, 1);
        }

        const assistantMessage: Message = {
          id: uuidv4(),
          text: response.reply,
          author: 'assistant',
          timestamp: new Date()
        };

        this.messages.push(assistantMessage);
        this.isLoading = false;
        this.health = {
          ...this.health!,
          memorySize: response.memory.length
        };
        this.scrollToBottom();
      },
      error: (err) => {
        console.error('Failed to run agent:', err);
        const loadingIndex = this.messages.findIndex(m => m.isLoading);
        if (loadingIndex >= 0) {
          this.messages.splice(loadingIndex, 1);
        }
        
        const errorMessage: Message = {
          id: uuidv4(),
          text: 'Sorry, I encountered an error. Please try again.',
          author: 'assistant',
          timestamp: new Date()
        };
        this.messages.push(errorMessage);
        this.isLoading = false;
      }
    });
  }

  clearHistory(): void {
    if (confirm('Are you sure you want to clear the conversation history?')) {
      this.agentService.clearMemory().subscribe({
        next: () => {
          this.messages = [];
          this.health = { ...this.health!, memorySize: 0 };
        },
        error: (err) => console.error('Failed to clear memory:', err)
      });
    }
  }

  updateWorkspace(): void {
    if (this.newWorkspacePath.trim()) {
      this.agentService.setWorkspace(this.newWorkspacePath).subscribe({
        next: () => {
          this.loadWorkspace();
          this.newWorkspacePath = '';
          this.showSettings = false;
        },
        error: (err) => console.error('Failed to update workspace:', err)
      });
    }
  }

  toggleSidebar(): void {
    this.showSidebar = !this.showSidebar;
  }

  toggleSettings(): void {
    this.showSettings = !this.showSettings;
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      if (this.messagesContainer) {
        this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
      }
    }, 0);
  }
}
