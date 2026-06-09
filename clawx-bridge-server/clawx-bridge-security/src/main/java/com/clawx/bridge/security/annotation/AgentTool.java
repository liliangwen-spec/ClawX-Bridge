package com.clawx.bridge.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记可被 AI Agent / CLI 调用的工具方法。
 * <p>
 * name 作为 MCP tools/list 与 tools/call 的唯一标识；
 * inputSchema 为 JSON Schema 字符串，描述入参结构。
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AgentTool {

    /** MCP / CLI 工具唯一名称 */
    String name();

    /** 工具人类可读描述 */
    String description() default "";

    /** JSON Schema 字符串，描述 input 参数 */
    String inputSchema() default "{}";
}
