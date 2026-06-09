package com.clawx.bridge.security.registry;

import com.clawx.bridge.security.annotation.AgentTool;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 启动时扫描 Spring 容器中所有 @AgentTool 方法，供 MCP list/call 与 Picocli 动态注册使用。
 */
@Component
public class AgentToolRegistry implements ApplicationListener<ContextRefreshedEvent> {

    private final ApplicationContext applicationContext;
    private final Map<String, AgentToolDescriptor> tools = new LinkedHashMap<>();

    public AgentToolRegistry(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (!event.getApplicationContext().equals(this.applicationContext)) {
            return;
        }
        if (!tools.isEmpty()) {
            return;
        }
        scan();
    }

    private void scan() {
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            Class<?> targetClass = AopUtils.getTargetClass(bean);
            for (Method method : targetClass.getDeclaredMethods()) {
                AgentTool annotation = method.getAnnotation(AgentTool.class);
                if (annotation == null) {
                    continue;
                }
                method.setAccessible(true);
                tools.put(annotation.name(), new AgentToolDescriptor(
                        annotation.name(),
                        annotation.description(),
                        annotation.inputSchema(),
                        bean,
                        method
                ));
            }
        }
    }

    public Collection<AgentToolDescriptor> listAll() {
        return tools.values();
    }

    public Optional<AgentToolDescriptor> find(String name) {
        return Optional.ofNullable(tools.get(name));
    }
}
