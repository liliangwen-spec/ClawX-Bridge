package com.clawx.bridge.core.workflow;

import com.clawx.bridge.core.rpc.GenericRpcInvoker;
import com.clawx.bridge.core.rpc.GenericRpcRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yomahub.liteflow.core.FlowExecutor;
import com.yomahub.liteflow.flow.LiteflowResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 工作流编排执行服务：将画布 JSON 转为 LiteFlow 链并触发执行。
 */
@Service
public class WorkflowOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowOrchestrationService.class);

    private final FlowExecutor flowExecutor;
    private final GenericRpcInvoker rpcInvoker;
    private final ObjectMapper objectMapper;

    public WorkflowOrchestrationService(FlowExecutor flowExecutor,
                                        GenericRpcInvoker rpcInvoker,
                                        ObjectMapper objectMapper) {
        this.flowExecutor = flowExecutor;
        this.rpcInvoker = rpcInvoker;
        this.objectMapper = objectMapper;
    }

    /**
     * 根据工具名与入参执行已注册工作流。
     */
    public Object executeTool(String toolName, Map<String, Object> arguments) {
        log.info("Execute tool workflow: tool={}, args={}", toolName, arguments);

        // 演示链：demoChain 在 liteflow/flow.xml 中定义
        LiteflowResponse response = flowExecutor.execute2Resp("demoChain", arguments);
        if (!response.isSuccess()) {
            throw new IllegalStateException("LiteFlow chain failed: " + response.getMessage());
        }

        Map<String, Object> chainData = new HashMap<>();
        chainData.put("chain", "demoChain");
        chainData.put("success", response.isSuccess());
        chainData.put("message", response.getMessage() == null ? "OK" : response.getMessage());
        Object rpcResult = rpcInvoker.invoke(new GenericRpcRequest(
                stringArg(arguments, "applicationName", "demo-app"),
                stringArg(arguments, "interfaceName", "com.demo.UserService"),
                stringArg(arguments, "methodName", "getUser"),
                arguments
        ));

        Map<String, Object> merged = new HashMap<>();
        merged.put("tool", toolName);
        merged.put("liteflow", chainData);
        merged.put("rpc", rpcResult);
        return merged;
    }

    /**
     * 接收前端画布 JSON 并持久化（骨架：日志 + 返回规范化 EL）。
     */
    public WorkflowDefinition saveWorkflow(WorkflowDefinition definition) {
        log.info("Save workflow: chainId={}, el={}", definition.chainId(), definition.liteflowEl());
        return definition;
    }

    private static String stringArg(Map<String, Object> args, String key, String defaultValue) {
        Object value = args.get(key);
        return value == null ? defaultValue : String.valueOf(value);
    }
}
