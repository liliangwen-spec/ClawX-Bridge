package com.clawx.bridge.security.registry;

import java.lang.reflect.Method;

/**
 * 扫描 @AgentTool 后缓存的工具元数据。
 */
public record AgentToolDescriptor(
        String name,
        String description,
        String inputSchema,
        Object bean,
        Method method
) {
}
