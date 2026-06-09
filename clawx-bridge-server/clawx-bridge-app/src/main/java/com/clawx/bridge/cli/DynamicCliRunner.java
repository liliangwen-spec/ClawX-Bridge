package com.clawx.bridge.cli;

import com.clawx.bridge.ClawxBridgeApplication;
import com.clawx.bridge.security.context.UserContext;
import com.clawx.bridge.security.registry.AgentToolDescriptor;
import com.clawx.bridge.security.registry.AgentToolRegistry;
import com.clawx.bridge.security.service.AgentToolExecutor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import picocli.CommandLine;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * Picocli 动态 CLI：根据 @AgentTool 元数据注册子命令。
 * <p>
 * 用法：{@code java -jar clawx-bridge-app.jar cli <tool_name> --args '{"userId":"1"}'}
 */
public final class DynamicCliRunner {

    private DynamicCliRunner() {
    }

    public static void run(String[] args) {
        try (ConfigurableApplicationContext ctx = SpringApplication.run(ClawxBridgeApplication.class, args)) {
            AgentToolRegistry registry = ctx.getBean(AgentToolRegistry.class);
            AgentToolExecutor executor = ctx.getBean(AgentToolExecutor.class);
            ObjectMapper mapper = ctx.getBean(ObjectMapper.class);

            CommandLine commandLine = new CommandLine(new RootCommand(registry, executor, mapper));

            for (AgentToolDescriptor tool : registry.listAll()) {
                commandLine.addSubcommand(tool.name(), new ToolCommand(tool.name(), executor, mapper));
            }

            String[] cliArgs = new String[args.length - 1];
            System.arraycopy(args, 1, cliArgs, 0, cliArgs.length);
            int exit = commandLine.execute(cliArgs);
            System.exit(exit);
        }
    }

    @CommandLine.Command(name = "jagent", description = "ClawX-Bridge dynamic CLI for @AgentTool methods")
    private static class RootCommand implements Callable<Integer> {
        private final AgentToolRegistry registry;

        RootCommand(AgentToolRegistry registry, AgentToolExecutor executor, ObjectMapper mapper) {
            this.registry = registry;
        }

        @Override
        public Integer call() {
            System.out.println("Available tools: " + registry.listAll().stream()
                    .map(AgentToolDescriptor::name)
                    .toList());
            return 0;
        }
    }

    @CommandLine.Command(description = "Invoke a registered @AgentTool")
    private static class ToolCommand implements Callable<Integer> {
        private final String toolName;
        private final AgentToolExecutor executor;
        private final ObjectMapper mapper;

        @CommandLine.Option(names = "--args", description = "JSON arguments", defaultValue = "{}")
        String jsonArgs;

        ToolCommand(String toolName, AgentToolExecutor executor, ObjectMapper mapper) {
            this.toolName = toolName;
            this.executor = executor;
            this.mapper = mapper;
        }

        @Override
        public Integer call() throws Exception {
            UserContext.set("cli-user", "HUMAN", Set.of("*"));
            try {
                Map<String, Object> arguments = mapper.readValue(jsonArgs, new TypeReference<>() {});
                Object result = executor.invoke(toolName, arguments);
                System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
                return 0;
            } finally {
                UserContext.clear();
            }
        }
    }
}
