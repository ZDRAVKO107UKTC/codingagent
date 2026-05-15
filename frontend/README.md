# CodingAgent Frontend

A modern Angular frontend for the CodingAgent Spring Boot backend, designed with a ChatGPT/Claude-like interface.

## Features

- 💬 **Real-time Chat Interface** - Chat with the AI coding agent
- 🎨 **Modern UI** - Beautiful, responsive design inspired by ChatGPT and Claude
- 🖥️ **Code Highlighting** - Syntax highlighting for code blocks with copy functionality
- 📱 **Responsive Design** - Works seamlessly on desktop, tablet, and mobile
- 🛠️ **Workspace Management** - Configure and manage your workspace path
- 💾 **Conversation History** - View and manage your conversation memory
- ⚡ **Real-time Status** - See agent status and memory information

## Prerequisites

- Node.js 18+ and npm
- Angular CLI 18+

## Installation

```bash
# Navigate to the frontend directory
cd frontend

# Install dependencies
npm install
```

## Development Server

```bash
npm start
```

Navigate to `http://localhost:4200/`. The application will automatically reload if you change any source files.

## Build

```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.

## Configuration

### Proxy Configuration

The development server is configured to proxy API requests to the backend. Edit `proxy.conf.json` to change the backend URL:

```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false,
    "changeOrigin": true
  }
}
```

## Project Structure

```
src/
├── app/
│   ├── components/
│   │   ├── chat-container/     # Main chat interface
│   │   └── message/            # Individual message component
│   ├── services/
│   │   ├── agent.service.ts    # Backend API interactions
│   │   └── syntax-highlight.service.ts  # Code highlighting
│   ├── pipes/
│   │   └── safe-html.pipe.ts   # HTML sanitization
│   ├── models/
│   │   └── index.ts            # TypeScript interfaces
│   └── app.component.ts        # Root component
├── index.html
├── main.ts
└── styles.scss                 # Global styles
```

## API Endpoints

The frontend integrates with the following backend endpoints:

- `POST /api/agent` - Execute agent with prompt
- `GET /api/agent/health` - Get agent health status
- `GET /api/workspace` - Get current workspace info
- `POST /api/workspace` - Set workspace path
- `GET /api/memory` - Get conversation history
- `DELETE /api/memory` - Clear conversation history

## Key Components

### ChatContainerComponent
Main chat interface with:
- Message history display
- Input area with keyboard shortcuts
- Sidebar with status and actions
- Settings for workspace configuration

### MessageComponent
Displays individual messages with:
- Different styling for user/assistant messages
- Code block detection and rendering
- Syntax highlighting with copy functionality
- Smooth animations

### AgentService
Handles all backend API communication:
- Prompt execution
- Health checks
- Workspace management
- Memory operations

## Keyboard Shortcuts

- **Enter** - Send message
- **Shift + Enter** - New line in message
- **Escape** - Close sidebar (mobile)

## Styling

The application uses SCSS for styling with a modern color scheme:
- Primary gradient: Purple (#667eea) to Dark Purple (#764ba2)
- Secondary gradient: Pink (#f093fb) to Red (#f5576c)
- Dark theme for code blocks with Atom One Dark syntax highlighting

## Browser Support

- Chrome/Edge 90+
- Firefox 88+
- Safari 14+

## Development Notes

- Uses Angular 18 with standalone components
- TypeScript strict mode enabled
- RxJS for reactive programming
- Highlight.js for code syntax highlighting
- Responsive mobile-first design

## License

MIT
