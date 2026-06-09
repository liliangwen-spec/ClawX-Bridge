package com.clawx.bridge.api;

import com.clawx.bridge.core.workflow.WorkflowDefinition;
import com.clawx.bridge.core.workflow.WorkflowOrchestrationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作流画布 REST API：接收前端序列化的节点/边 JSON。
 */
@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowOrchestrationService orchestrationService;

    public WorkflowController(WorkflowOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping
    public WorkflowDefinition save(@RequestBody WorkflowDefinition definition) {
        return orchestrationService.saveWorkflow(definition);
    }
}
