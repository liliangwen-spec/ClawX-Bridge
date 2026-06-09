# ClawX-Bridge

通过可视化画布编排传统 HTTP/RPC 服务，将其一键转换为 AI Agent 可调用的 **MCP** 协议服务或人类/脚本可用的 **CLI** 工具，并内置功能鉴权与动态数据脱敏。

## 工程拓扑

```
ClawX-Bridge/
├── package.json                 # pnpm workspace 根配置
├── pnpm-workspace.yaml
├── clawx-bridge-ui/             # Vue 3 + Vite + Element Plus + Vue Flow
└── clawx-bridge-server/         # Java 21 + Spring Boot 3 多模块
    ├── clawx-bridge-core/       # LiteFlow 编排 + RPC 泛化调用
    ├── clawx-bridge-security/   # @AgentTool、RBAC、Jackson 脱敏
    └── clawx-bridge-app/        # 启动入口、MCP 网关、Picocli CLI
```

## 快速开始

### 前置条件

- Node.js 20+
- pnpm 10+
- Java 21
- Maven 3.9+

### 启动后端

```bash
cd clawx-bridge-server
mvn -DskipTests package
java -jar clawx-bridge-app/target/clawx-bridge-app-0.1.0-SNAPSHOT.jar
```

服务默认端口：`8080`

### 启动前端

```bash
pnpm install
pnpm dev
```

前端默认端口：`5173`（代理 `/api` 与 `/mcp` 到后端）

### MCP 联调示例

**tools/list**

```bash
curl -s http://localhost:8080/mcp/tools/list \
  -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

**tools/call**

```bash
curl -s http://localhost:8080/mcp/tools/call \
  -H 'Content-Type: application/json' \
  -H 'X-User-Role: AI_AGENT' \
  -d '{"jsonrpc":"2.0","method":"tools/call","id":2,"params":{"name":"query_user_profile","arguments":{"userId":"u001"}}}'
```

### Picocli CLI

```bash
java -jar clawx-bridge-app/target/clawx-bridge-app-0.1.0-SNAPSHOT.jar cli query_user_profile --args '{"userId":"u001"}'
```

## 核心能力

| 模块 | 能力 |
|------|------|
| **core** | LiteFlow 链式编排、RPC 泛化调用骨架 |
| **security** | `@AgentTool` 注解、AOP 功能鉴权、`AI_AGENT` JSON 脱敏 |
| **app** | `/mcp/tools/list`、`/mcp/tools/call`（JSON-RPC 2.0）、动态 CLI |
| **ui** | 服务注册、Vue Flow 画布、Tool 鉴权配置页 |

## License

Apache-2.0 (待定)
