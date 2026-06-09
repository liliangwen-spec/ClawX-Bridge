package com.clawx.bridge.security.service;

import com.clawx.bridge.security.context.UserContext;
import com.clawx.bridge.security.desensitize.JsonDesensitizationService;
import com.clawx.bridge.security.registry.AgentToolDescriptor;
import com.clawx.bridge.security.registry.AgentToolRegistry;
import org.springframework.aop.support.AopUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 统一工具执行入口：反射调用 @AgentTool 方法并应用脱敏。
 */
@Service
public class AgentToolExecutor {

    private final AgentToolRegistry registry;
    private final JsonDesensitizationService desensitizationService;

    public AgentToolExecutor(AgentToolRegistry registry,
                             JsonDesensitizationService desensitizationService) {
        this.registry = registry;
        this.desensitizationService = desensitizationService;
    }

    @SuppressWarnings("unchecked")
    public Object invoke(String toolName, Map<String, Object> arguments) throws Exception {
        if (!UserContext.hasToolPermission(toolName)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No permission for tool: " + toolName
            );
        }
        AgentToolDescriptor descriptor = registry.find(toolName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown tool: " + toolName));

        Object bean = descriptor.bean();
        Method method = AopUtils.selectInvocableMethod(descriptor.method(), bean.getClass());
        Object[] args = resolveArguments(method, arguments);
        Object result = method.invoke(bean, args);
        return desensitizationService.desensitizeIfNeeded(result);
    }

    private Object[] resolveArguments(Method method, Map<String, Object> arguments) {
        Class<?>[] paramTypes = method.getParameterTypes();
        if (paramTypes.length == 0) {
            return new Object[0];
        }
        if (paramTypes.length == 1 && Map.class.isAssignableFrom(paramTypes[0])) {
            return new Object[]{arguments};
        }
        throw new IllegalArgumentException("Unsupported @AgentTool method signature: " + method);
    }
}
