package com.clawx.bridge.core.workflow;

import java.util.List;
import java.util.Map;

/**
 * 前端画布序列化后的工作流定义（与 LiteFlow EL/JSON 规则对应）。
 */
public record WorkflowDefinition(
        String chainId,
        String chainName,
        List<WorkflowNode> nodes,
        List<WorkflowEdge> edges,
        String liteflowEl
) {

    public record WorkflowNode(
            String id,
            String type,
            Map<String, Object> data
    ) {
    }

    public record WorkflowEdge(
            String id,
            String source,
            String target
    ) {
    }
}
