package com.clawx.bridge.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class McpGatewayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listTools_returnsJsonRpcSuccess() throws Exception {
        mockMvc.perform(post("/mcp/tools/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jsonrpc":"2.0","method":"tools/list","id":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jsonrpc").value("2.0"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.result.tools[0].name").value("query_user_profile"));
    }

    @Test
    void callTool_returnsDesensitizedJsonRpcSuccess() throws Exception {
        mockMvc.perform(post("/mcp/tools/call")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Role", "AI_AGENT")
                        .content("""
                                {"jsonrpc":"2.0","method":"tools/call","id":2,
                                 "params":{"name":"query_user_profile","arguments":{"userId":"u001"}}}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jsonrpc").value("2.0"))
                .andExpect(jsonPath("$.result.isError").value(false))
                .andExpect(jsonPath("$.result.content[0].type").value("text"));
    }
}
