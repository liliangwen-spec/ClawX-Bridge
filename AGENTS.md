# AGENTS.md

Guidance for AI agents working in the ClawX-Bridge monorepo.

## Project overview

ClawX-Bridge orchestrates HTTP/RPC services on a visual canvas and exposes them as MCP tools or Picocli CLI commands, with RBAC and JSON desensitization for `AI_AGENT` role.

## Monorepo layout

```
ClawX-Bridge/
├── package.json / pnpm-workspace.yaml
├── clawx-bridge-ui/          # Vue 3 + Vite + Element Plus + Vue Flow
└── clawx-bridge-server/      # Java 21 + Spring Boot 3 (Maven multi-module)
    ├── clawx-bridge-core/
    ├── clawx-bridge-security/
    └── clawx-bridge-app/
```

## Cursor Cloud specific instructions

### Prerequisites

- Node.js 20+, pnpm 10+
- Java 21, Maven 3.8+ (`sudo apt-get install -y maven` if missing)

### Install dependencies

```bash
pnpm install
cd clawx-bridge-server && mvn -q -DskipTests package
```

### Start services (dev)

**Backend** (port 8080):

```bash
cd clawx-bridge-server
java -jar clawx-bridge-app/target/clawx-bridge-app-0.1.0-SNAPSHOT.jar
```

**Frontend** (port 5173, proxies `/api` and `/mcp` to 8080):

```bash
pnpm dev
```

### Lint / test / build

| Area | Command |
|------|---------|
| UI build | `pnpm run build:ui` |
| UI typecheck | `pnpm --filter clawx-bridge-ui typecheck` |
| Server build | `pnpm run build:server` or `cd clawx-bridge-server && mvn package` |
| Server test | `cd clawx-bridge-server && mvn -pl clawx-bridge-app -Dtest=McpGatewayControllerTest test` |

### MCP smoke test

```bash
curl -s http://localhost:8080/mcp/tools/list \
  -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

Headers `X-User-Id`, `X-User-Role`, `X-Permitted-Tools` control auth context.

### Git workflow

- Default branch: `main`
- Feature branches: `cursor/<descriptive-name>-2315`
