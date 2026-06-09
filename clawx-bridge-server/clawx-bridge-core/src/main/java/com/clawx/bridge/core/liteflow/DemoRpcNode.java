package com.clawx.bridge.core.liteflow;

import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeComponent;

/**
 * LiteFlow 演示节点：标记编排链已执行，供 MCP/CLI 联调验证。
 */
@LiteflowComponent("demoRpcNode")
public class DemoRpcNode extends NodeComponent {

    @Override
    public void process() {
        // 生产环境可在此读取 Slot 上下文并触发 HTTP/RPC 南向调用
    }
}
