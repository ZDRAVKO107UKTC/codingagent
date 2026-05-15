# Docker Setup Guide for CodingAgent

## Prerequisites

- Docker Desktop installed and running
- Docker Compose (included with Docker Desktop)

## Quick Start

```bash
# Build and start all services (backend, frontend, ollama)
docker-compose up --build

# The frontend will be available at http://localhost:4200
# The backend API will be available at http://localhost:8080
# Ollama will be available at http://localhost:11434
```

## Services

The docker-compose.yml includes three services:

1. **Frontend** (port 4200) - Angular application served with nginx
2. **Backend** (port 8080) - Spring Boot application
3. **Ollama** (port 11434) - Local LLM server

## Pull the Ollama Model

After starting the containers, you need to pull the required model:

```bash
# Pull the qwen2.5-coder:7b model
docker exec -it codingagent-ollama-1 ollama pull qwen2.5-coder:7b
```

## Useful Commands

```bash
# Start all services in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Stop and remove volumes (cleans everything)
docker-compose down -v

# Restart specific service
docker-compose restart frontend

# Rebuild and start specific service
docker-compose up --build frontend
```

## Development

### Frontend Only

If you want to run only the frontend with Docker:

```bash
docker-compose up --build frontend
```

### Backend Only

If you want to run only the backend with Docker:

```bash
docker-compose up --build backend
```

## Troubleshooting

### Port Already in Use

If ports are already in use, modify the ports in docker-compose.yml:

```yaml
ports:
  - "4201:80"  # Change 4200 to 4201
```

### Permission Issues

On Windows, make sure Docker Desktop has proper file access permissions.

### Ollama Model Not Found

Make sure to pull the model after starting the containers:
```bash
docker exec -it codingagent-ollama-1 ollama pull qwen2.5-coder:7b
```

### Backend Can't Connect to Ollama

The backend is configured to connect to Ollama via `host.docker.internal:11434`, which allows Docker containers to access services on the host machine. If you're running Ollama inside Docker, it will use the internal network.

## Production Deployment

For production, you may want to:

1. Use environment variables for configuration
2. Add SSL/TLS certificates
3. Use a reverse proxy like Traefik or Nginx
4. Set up proper volume mounts for persistence
5. Configure resource limits

## File Structure

```
.
├── Dockerfile              # Backend Dockerfile
├── docker-compose.yml      # Multi-service orchestration
├── frontend/
│   ├── Dockerfile          # Frontend Dockerfile
│   └── nginx.conf          # Nginx configuration
└── workspace/              # Shared workspace volume
```
