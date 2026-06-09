package com.clawx.bridge.tool;

import com.clawx.bridge.core.workflow.WorkflowOrchestrationService;
import com.clawx.bridge.security.annotation.AgentTool;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 演示用 @AgentTool 工作流工具，供 MCP list/call 与 Picocli 联调。
 */
@Service
public class DemoWorkflowTools {

    private final WorkflowOrchestrationService orchestrationService;

    public DemoWorkflowTools(WorkflowOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @AgentTool(
            name = "query_user_profile",
            description = "通过编排链查询用户画像（HTTP + RPC 组合演示）",
            inputSchema = """
                    {
                      "type": "object",
                      "properties": {
                        "userId": { "type": "string", "description": "用户 ID" },
                        "applicationName": { "type": "string" },
                        "interfaceName": { "type": "string" },
                        "methodName": { "type": "string" }
                      },
                      "required": ["userId"]
                    }
                    """
    )
    public Map<String, Object> queryUserProfile(Map<String, Object> arguments) {
        Object result = orchestrationService.executeTool("query_user_profile", arguments);
        if (result instanceof Map<?, ?> map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> cast = (Map<String, Object>) map;
            return cast;
        }
        return Map.of("result", result);
    }
}
