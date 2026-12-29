import { Injectable } from '@angular/core';
import hljs from 'highlight.js/lib/common';

@Injectable({
  providedIn: 'root'
})
export class SyntaxHighlightService {

  /** Always returns escaped HTML: the result is rendered as trusted markup. */
  highlight(code: string, language: string): string {
    const known = hljs.getLanguage(language) ? language : 'plaintext';
    return hljs.highlight(code, { language: known, ignoreIllegals: true }).value;
  }
}
