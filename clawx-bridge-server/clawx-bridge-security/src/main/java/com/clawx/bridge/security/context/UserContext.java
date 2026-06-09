package com.clawx.bridge.security.context;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 请求级用户上下文，通过 ThreadLocal 在 MCP / HTTP / CLI 链路中传递。
 */
public final class UserContext {

    private static final ThreadLocal<Holder> CONTEXT = ThreadLocal.withInitial(Holder::new);

    private UserContext() {
    }

    public static void set(String userId, String role, Set<String> permittedTools) {
        Holder holder = CONTEXT.get();
        holder.userId = userId;
        holder.role = role;
        holder.permittedTools = new HashSet<>(permittedTools);
    }

    public static void clear() {
        CONTEXT.remove();
    }

    public static String getUserId() {
        return CONTEXT.get().userId;
    }

    public static String getRole() {
        return CONTEXT.get().role;
    }

    public static boolean isAiAgent() {
        return "AI_AGENT".equalsIgnoreCase(CONTEXT.get().role);
    }

    public static boolean hasToolPermission(String toolName) {
        Set<String> tools = CONTEXT.get().permittedTools;
        return tools.contains("*") || tools.contains(toolName);
    }

    public static Set<String> getPermittedTools() {
        return Collections.unmodifiableSet(CONTEXT.get().permittedTools);
    }

    private static final class Holder {
        private String userId = "anonymous";
        private String role = "HUMAN";
        private Set<String> permittedTools = Set.of("*");
    }
}
