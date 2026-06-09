package com.clawx.bridge.security.aspect;

import com.clawx.bridge.security.annotation.AgentTool;
import com.clawx.bridge.security.context.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * 功能鉴权切面：校验 UserContext 是否拥有当前 @AgentTool 的执行权限。
 */
@Aspect
@Component
public class AgentToolAuthAspect {

    @Around("@annotation(agentTool)")
    public Object authorize(ProceedingJoinPoint joinPoint, AgentTool agentTool) throws Throwable {
        String toolName = agentTool.name();
        if (!UserContext.hasToolPermission(toolName)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User " + UserContext.getUserId() + " has no permission to execute tool: " + toolName
            );
        }
        return joinPoint.proceed();
    }

    @Around("@within(com.clawx.bridge.security.annotation.AgentTool)")
    public Object authorizeClassLevel(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AgentTool agentTool = signature.getMethod().getAnnotation(AgentTool.class);
        if (agentTool != null) {
            return authorize(joinPoint, agentTool);
        }
        return joinPoint.proceed();
    }
}
