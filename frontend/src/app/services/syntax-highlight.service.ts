import { Injectable } from '@angular/core';
import hljs from 'highlight.js';

@Injectable({
  providedIn: 'root'
})
export class SyntaxHighlightService {

  constructor() { }

  highlight(code: string, language: string = 'plaintext'): string {
    try {
      return hljs.highlight(code, { language, ignoreIllegals: true }).value;
    } catch (e) {
      return code;
    }
  }

  isCodeBlock(text: string): boolean {
    return /```[\s\S]*?```/g.test(text);
  }

  extractCodeBlocks(text: string): Array<{ code: string; language: string }> {
    const codeBlockRegex = /```(\w+)?\n([\s\S]*?)```/g;
    const matches = [...text.matchAll(codeBlockRegex)];
    return matches.map(match => ({
      language: match[1] || 'plaintext',
      code: match[2].trim()
    }));
  }

  formatMessage(text: string): string {
    const codeBlockRegex = /```(\w+)?\n([\s\S]*?)```/g;
    return text.replace(codeBlockRegex, (match, language, code) => {
      const lang = language || 'plaintext';
      const highlighted = this.highlight(code.trim(), lang);
      return `<pre class="code-block"><code class="language-${lang}">${highlighted}</code></pre>`;
    });
  }
}
