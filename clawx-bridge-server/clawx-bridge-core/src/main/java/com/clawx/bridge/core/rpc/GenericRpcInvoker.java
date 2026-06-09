package com.clawx.bridge.core.rpc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * RPC 泛化调用组件（骨架实现）。
 * <p>
 * 生产环境可对接 Dubbo GenericService、gRPC dynamic stub 等；
 * 当前以日志 + 模拟响应支撑前后端联调。
 */
@Component
public class GenericRpcInvoker {

    private static final Logger log = LoggerFactory.getLogger(GenericRpcInvoker.class);

    public Object invoke(GenericRpcRequest request) {
        log.info("Generic RPC invoke: app={}, iface={}, method={}, params={}",
                request.applicationName(),
                request.interfaceName(),
                request.methodName(),
                request.parameters());

        Map<String, Object> mock = new HashMap<>();
        mock.put("status", "OK");
        mock.put("application", request.applicationName());
        mock.put("interface", request.interfaceName());
        mock.put("method", request.methodName());
        mock.put("result", request.parameters());
        mock.put("password", "should-be-masked-for-ai-agent");
        mock.put("amount_hidden", 99999);
        return mock;
    }
}
