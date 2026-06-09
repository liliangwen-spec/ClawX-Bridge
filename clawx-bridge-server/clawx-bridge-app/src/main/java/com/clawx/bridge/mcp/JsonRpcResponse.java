package com.clawx.bridge.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * JSON-RPC 2.0 响应体。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record JsonRpcResponse(
        String jsonrpc,
        Object result,
        JsonRpcError error,
        Object id
) {

    public static JsonRpcResponse success(Object id, Object result) {
        return new JsonRpcResponse("2.0", result, null, id);
    }

    public static JsonRpcResponse failure(Object id, int code, String message) {
        return new JsonRpcResponse("2.0", null, new JsonRpcError(code, message, null), id);
    }

    public record JsonRpcError(int code, String message, Object data) {
    }
}
