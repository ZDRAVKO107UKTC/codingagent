import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { Message } from '../../models/index';
import { SyntaxHighlightService } from '../../services/syntax-highlight.service';
import { CommonModule } from '@angular/common';
import { SafeHtmlPipe } from '../../pipes/safe-html.pipe';

@Component({
  selector: 'app-message',
  standalone: true,
  imports: [CommonModule, SafeHtmlPipe],
  templateUrl: './message.component.html',
  styleUrls: ['./message.component.scss']
})
export class MessageComponent implements OnInit {
  @Input() message!: Message;
  @Output() copyCode = new EventEmitter<string>();

  formattedText: string = '';
  codeBlocks: Array<{ code: string; language: string; highlighted: string }> = [];

  constructor(private highlightService: SyntaxHighlightService) { }

  ngOnInit() {
    if (this.message.author === 'assistant') {
      this.formatMessage(this.message.text);
    } else {
      this.formattedText = this.message.text;
    }
  }

  private formatMessage(text: string): void {
    const codeBlockRegex = /```(\w*)\n?([\s\S]*?)```/g;
    let lastIndex = 0;
    let match;
    this.codeBlocks = [];
    const parts: string[] = [];

    while ((match = codeBlockRegex.exec(text)) !== null) {
      // Add text before code block
      if (match.index > lastIndex) {
        parts.push(text.substring(lastIndex, match.index));
      }

      const language = match[1] || 'plaintext';
      const code = match[2].trim();
      const highlighted = this.highlightService.highlight(code, language);

      this.codeBlocks.push({
        code,
        language,
        highlighted
      });

      parts.push(`[CODE_BLOCK_${this.codeBlocks.length - 1}]`);
      lastIndex = match.index + match[0].length;
    }

    // Add remaining text
    if (lastIndex < text.length) {
      parts.push(text.substring(lastIndex));
    }

    this.formattedText = parts.join('');
  }

  onCopyCode(code: string): void {
    navigator.clipboard.writeText(code).then(() => {
      this.copyCode.emit(code);
    });
  }

  isCodeBlockPlaceholder(text: string): boolean {
    return /^\[CODE_BLOCK_\d+\]$/.test(text.trim());
  }

  getCodeBlockIndex(text: string): number {
    const match = text.match(/\[CODE_BLOCK_(\d+)\]/);
    return match ? parseInt(match[1], 10) : -1;
  }

  getTextParts(): string[] {
    return this.formattedText.split(/(\[CODE_BLOCK_\d+\])/);
  }
}
