package com.clawx.bridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ClawX-Bridge 启动入口：MCP 网关 + LiteFlow 编排 + Picocli CLI。
 */
@SpringBootApplication(scanBasePackages = "com.clawx.bridge")
public class ClawxBridgeApplication {

    public static void main(String[] args) {
        if (args.length > 0 && "cli".equals(args[0])) {
            com.clawx.bridge.cli.DynamicCliRunner.run(args);
            return;
        }
        SpringApplication.run(ClawxBridgeApplication.class, args);
    }
}
