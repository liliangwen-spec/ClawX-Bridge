package com.clawx.bridge.core.rpc;

import java.util.Map;

/**
 * 泛化 RPC 调用请求：通过应用名、接口名、方法名及 Map 入参完成南向调用。
 */
public record GenericRpcRequest(
        String applicationName,
        String interfaceName,
        String methodName,
        Map<String, Object> parameters
) {
}
