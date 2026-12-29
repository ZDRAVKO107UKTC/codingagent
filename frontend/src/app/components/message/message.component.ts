import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { Message } from '../../models/index';
import { SyntaxHighlightService } from '../../services/syntax-highlight.service';
import { SafeHtmlPipe } from '../../pipes/safe-html.pipe';

type MessagePart =
  | { kind: 'text'; text: string }
  | { kind: 'code'; code: string; language: string; highlighted: string };

@Component({
  selector: 'app-message',
  imports: [SafeHtmlPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './message.component.html',
  styleUrl: './message.component.scss'
})
export class MessageComponent {
  private readonly highlighter = inject(SyntaxHighlightService);

  readonly message = input.required<Message>();

  readonly parts = computed<MessagePart[]>(() => {
    const { text, author } = this.message();
    return author === 'assistant' ? this.split(text) : [{ kind: 'text', text }];
  });

  copyCode(code: string): void {
    navigator.clipboard.writeText(code).catch(err => console.error('Copy failed:', err));
  }

  private split(text: string): MessagePart[] {
    const parts: MessagePart[] = [];
    let last = 0;
    for (const match of text.matchAll(/```(\w*)\n?([\s\S]*?)```/g)) {
      if (match.index > last) {
        parts.push({ kind: 'text', text: text.slice(last, match.index) });
      }
      const language = match[1] || 'plaintext';
      const code = match[2].trim();
      parts.push({ kind: 'code', code, language, highlighted: this.highlighter.highlight(code, language) });
      last = match.index + match[0].length;
    }
    if (last < text.length) {
      parts.push({ kind: 'text', text: text.slice(last) });
    }
    return parts;
  }
}
