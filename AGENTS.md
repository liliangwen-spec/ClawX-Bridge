# AGENTS.md

Guidance for AI agents working in the ClawX-Bridge repository.

## Project overview

**ClawX-Bridge** is intended to orchestrate traditional HTTP/RPC services on a visual canvas and convert them into MCP protocol services (for AI agents) or CLI tools (for humans/scripts), with authentication and dynamic data desensitization.

**Current state:** The repository is a stub. As of the initial commit, it contains only `README.md`. There is no application source code, dependency manifest, Docker Compose stack, CI configuration, or test suite yet.

## Cursor Cloud specific instructions

### Repository status

- **No services to start.** There is no backend, frontend, database, or Docker stack in this repo yet.
- **No dependency install step.** There is no `package.json`, `go.mod`, `pyproject.toml`, `requirements.txt`, or similar manifest. The VM update script is a no-op until dependencies are added.
- **No lint, test, or build commands** are defined until application code lands.

### When application code is added

Future agents should update this section with:

1. Package manager and install command (e.g. `pnpm install`, `uv sync`).
2. Required services (API, UI, database, Redis, etc.) and how to start them in dev mode.
3. Lint, test, and dev-server commands from the project's README or `package.json` scripts.
4. Any non-obvious environment variables or secrets needed for local development.

### Available VM tooling

The cloud VM provides standard development tools that will be useful once the project is scaffolded:

| Tool | Notes |
|------|--------|
| Node.js | v22.x via nvm |
| pnpm / npm | Available via nvm |
| Python | 3.12.x |
| git | 2.43.x |

Docker is not pre-installed on the VM. If the project later requires Docker, follow the cloud agent Docker setup instructions.

### Git workflow

- Default branch: `main`
- Feature branches: `cursor/<descriptive-name>-2315`

### Related projects (external)

- [ClawX](https://github.com/ValueCell-ai/ClawX) — Desktop GUI for OpenClaw AI agents (TypeScript/Electron, uses `pnpm run init`).
- [openclaw-mcp-bridge](https://github.com/fxstein/openclaw-mcp-bridge) — OpenClaw plugin bridging MCP servers into agent tools.

These are separate repositories and are not vendored into ClawX-Bridge.
