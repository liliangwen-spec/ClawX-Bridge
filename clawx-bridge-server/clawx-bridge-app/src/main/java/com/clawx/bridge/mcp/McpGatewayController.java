package com.clawx.bridge.mcp;

import com.clawx.bridge.security.context.UserContext;
import com.clawx.bridge.security.registry.AgentToolDescriptor;
import com.clawx.bridge.security.registry.AgentToolRegistry;
import com.clawx.bridge.security.service.AgentToolExecutor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * MCP 协议网关：符合 JSON-RPC 2.0 的 tools/list 与 tools/call。
 */
@RestController
@RequestMapping("/mcp")
public class McpGatewayController {

    private final AgentToolRegistry toolRegistry;
    private final AgentToolExecutor toolExecutor;
    private final ObjectMapper objectMapper;

    public McpGatewayController(AgentToolRegistry toolRegistry,
                                  AgentToolExecutor toolExecutor,
                                  ObjectMapper objectMapper) {
        this.toolRegistry = toolRegistry;
        this.toolExecutor = toolExecutor;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/tools/list")
    public JsonRpcResponse listTools(
            @RequestBody JsonRpcRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "mcp-client") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "AI_AGENT") String role,
            @RequestHeader(value = "X-Permitted-Tools", defaultValue = "*") String permittedTools
    ) {
        bindUserContext(userId, role, permittedTools);
        try {
            if (!request.isValid()) {
                return JsonRpcResponse.failure(request.id(), -32600, "Invalid JSON-RPC request");
            }
            if (!"tools/list".equals(request.method())) {
                return JsonRpcResponse.failure(request.id(), -32601, "Method not found: " + request.method());
            }

            List<Map<String, Object>> tools = new ArrayList<>();
            for (AgentToolDescriptor descriptor : toolRegistry.listAll()) {
                if (!UserContext.hasToolPermission(descriptor.name())) {
                    continue;
                }
                Map<String, Object> tool = new HashMap<>();
                tool.put("name", descriptor.name());
                tool.put("description", descriptor.description());
                tool.put("inputSchema", parseSchema(descriptor.inputSchema()));
                tools.add(tool);
            }

            Map<String, Object> result = Map.of("tools", tools);
            return JsonRpcResponse.success(request.id(), result);
        } finally {
            UserContext.clear();
        }
    }

    @PostMapping("/tools/call")
    public JsonRpcResponse callTool(
            @RequestBody JsonRpcRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "mcp-client") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "AI_AGENT") String role,
            @RequestHeader(value = "X-Permitted-Tools", defaultValue = "*") String permittedTools
    ) {
        bindUserContext(userId, role, permittedTools);
        try {
            if (!request.isValid()) {
                return JsonRpcResponse.failure(request.id(), -32600, "Invalid JSON-RPC request");
            }
            if (!"tools/call".equals(request.method())) {
                return JsonRpcResponse.failure(request.id(), -32601, "Method not found: " + request.method());
            }

            JsonNode params = request.params();
            if (params == null || !params.hasNonNull("name")) {
                return JsonRpcResponse.failure(request.id(), -32602, "Invalid params: name is required");
            }

            String toolName = params.get("name").asText();
            if (!UserContext.hasToolPermission(toolName)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No permission for tool: " + toolName);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> arguments = params.has("arguments")
                    ? objectMapper.convertValue(params.get("arguments"), Map.class)
                    : Map.of();

            Object rawResult = toolExecutor.invoke(toolName, arguments);
            Map<String, Object> result = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", objectMapper.valueToTree(rawResult).toString()
                    )),
                    "isError", false
            );
            return JsonRpcResponse.success(request.id(), result);
        } catch (ResponseStatusException ex) {
            return JsonRpcResponse.failure(request.id(), -32000, ex.getReason());
        } catch (Exception ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            String message = cause.getMessage();
            if (message == null && cause instanceof ResponseStatusException rse) {
                message = rse.getReason();
            }
            if (message == null) {
                message = cause.getClass().getSimpleName();
            }
            return JsonRpcResponse.failure(request.id(), -32000, message);
        } finally {
            UserContext.clear();
        }
    }

    private void bindUserContext(String userId, String role, String permittedToolsHeader) {
        Set<String> permitted = "*".equals(permittedToolsHeader.trim())
                ? Set.of("*")
                : Set.of(permittedToolsHeader.split(","));
        UserContext.set(userId, role, permitted);
    }

    private Object parseSchema(String schemaJson) {
        try {
            return objectMapper.readValue(schemaJson, Object.class);
        } catch (Exception e) {
            return Map.of();
        }
    }
}
