package com.clawx.bridge.mcp;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * JSON-RPC 2.0 请求体。
 */
public record JsonRpcRequest(
        String jsonrpc,
        String method,
        JsonNode params,
        Object id
) {
    public boolean isValid() {
        return "2.0".equals(jsonrpc);
    }
}
